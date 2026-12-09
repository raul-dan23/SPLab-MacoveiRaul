package com.example.reno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.reno.entity.RenovationEntity;
import com.example.reno.repository.CrudRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    CrudRepository<RenovationEntity, Long> renovationRepository;

    private long create(String url, String json) throws Exception {
        String body = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void fullFlowAddViewSummary() throws Exception {
        long reno = create("/api/renovations", "{\"name\":\"Flat\",\"budgetLimit\":1000}");
        long kitchen = create("/api/renovations/" + reno + "/rooms", "{\"name\":\"Kitchen\",\"areaSqm\":12.5}");
        long bath = create("/api/renovations/" + reno + "/rooms", "{\"name\":\"Bath\",\"areaSqm\":6}");
        long paint = create("/api/rooms/" + kitchen + "/tasks", "{\"title\":\"Paint\",\"priority\":\"LOW\"}");
        long tiles = create("/api/rooms/" + kitchen + "/tasks", "{\"title\":\"Tiles\",\"priority\":\"HIGH\"}");
        long pipes = create("/api/rooms/" + bath + "/tasks", "{\"title\":\"Pipes\"}");

        create("/api/tasks/" + paint + "/items", "{\"type\":\"EXPENSE\",\"cost\":300}");
        create("/api/tasks/" + paint + "/items", "{\"type\":\"DURATION\",\"minutes\":120}");
        create("/api/tasks/" + tiles + "/items", "{\"type\":\"EXPENSE\",\"cost\":700.50}");
        create("/api/tasks/" + tiles + "/items", "{\"type\":\"PHOTO\",\"url\":\"http://img/a.jpg\"}");
        create("/api/tasks/" + tiles + "/items", "{\"type\":\"NOTE\",\"text\":\"check level\",\"style\":\"UPPER\"}");
        create("/api/tasks/" + pipes + "/items", "{\"type\":\"DURATION\",\"minutes\":60}");

        mvc.perform(put("/api/tasks/" + paint + "/status").contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        // view
        mvc.perform(get("/api/renovations/" + reno + "/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("RENOVATION"))
                .andExpect(jsonPath("$.children.length()").value(2))
                .andExpect(jsonPath("$.children[0].children[1].children.length()").value(3))
                .andExpect(jsonPath("$.children[0].children[1].children[2].attributes.style").value("UPPER"));

        // summary: cost 1000.50 > buget 1000 -> alerta; 1 din 3 task-uri DONE; 3 ore
        mvc.perform(get("/api/renovations/" + reno + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCost").value(1000.50))
                .andExpect(jsonPath("$.overBudget").value(true))
                .andExpect(jsonPath("$.alert").value("Over budget by 0.50 RON"))
                .andExpect(jsonPath("$.totalHours").value(3.0))
                .andExpect(jsonPath("$.progressPercent").value(33.3))
                .andExpect(jsonPath("$.topTasksByCost[0].title").value("Tiles"))
                .andExpect(jsonPath("$.rooms.length()").value(2));

        mvc.perform(get("/api/renovations/" + reno + "/toc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1]").value("1. Kitchen"))
                .andExpect(jsonPath("$[2]").value("1.1 Paint [DONE]"));

        mvc.perform(get("/api/renovations/" + reno + "/render"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("- CHECK LEVEL")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("[photo] http://img/a.jpg")));

        // delete in cascada
        mvc.perform(delete("/api/renovations/" + reno)).andExpect(status().isNoContent());
        mvc.perform(get("/api/renovations/" + reno)).andExpect(status().isNotFound());
        mvc.perform(get("/api/renovations/" + reno + "/tree")).andExpect(status().isNotFound());
    }

    @Test
    void renovationCrudThroughCommands() throws Exception {
        long id = create("/api/renovations", "{\"name\":\"Old\",\"budgetLimit\":10}");
        mvc.perform(put("/api/renovations/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New\",\"budgetLimit\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New"));
        mvc.perform(get("/api/renovations/" + id)).andExpect(jsonPath("$.name").value("New"));
        mvc.perform(get("/api/renovations")).andExpect(status().isOk());
        mvc.perform(delete("/api/renovations/" + id)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/renovations/" + id)).andExpect(status().isNotFound());
        mvc.perform(put("/api/renovations/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"x\",\"budgetLimit\":1}")).andExpect(status().isNotFound());
    }

    @Test
    void validationErrorsReturn400() throws Exception {
        mvc.perform(post("/api/renovations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"budgetLimit\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(2));

        long reno = create("/api/renovations", "{\"name\":\"V\",\"budgetLimit\":1}");
        long room = create("/api/renovations/" + reno + "/rooms", "{\"name\":\"R\",\"areaSqm\":1}");
        long task = create("/api/rooms/" + room + "/tasks", "{\"title\":\"T\"}");

        mvc.perform(post("/api/rooms/" + room + "/tasks").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
        // campuri lipsa pentru tipul item-ului
        mvc.perform(post("/api/tasks/" + task + "/items").contentType(MediaType.APPLICATION_JSON).content("{\"type\":\"NOTE\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/tasks/" + task + "/items").contentType(MediaType.APPLICATION_JSON).content("{\"type\":\"DURATION\",\"minutes\":0}"))
                .andExpect(status().isBadRequest());
        // enum necunoscut
        mvc.perform(post("/api/tasks/" + task + "/items").contentType(MediaType.APPLICATION_JSON).content("{\"type\":\"VIDEO\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/tasks/" + task + "/status").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"FINISHED\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingParentsReturn404() throws Exception {
        mvc.perform(post("/api/renovations/9999/rooms").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"R\",\"areaSqm\":1}")).andExpect(status().isNotFound());
        mvc.perform(post("/api/rooms/9999/tasks").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"T\"}")).andExpect(status().isNotFound());
        mvc.perform(post("/api/tasks/9999/items").contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"EXPENSE\",\"cost\":1}")).andExpect(status().isNotFound());
        mvc.perform(put("/api/tasks/9999/status").contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"DONE\"}")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/rooms/9999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/tasks/9999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/items/9999")).andExpect(status().isNotFound());
    }

    @Test
    void adapterDelegatesToJpaRepository() {
        RenovationEntity saved = renovationRepository.save(new RenovationEntity("Adapter", new BigDecimal("5")));
        assertTrue(renovationRepository.existsById(saved.getId()));
        Optional<RenovationEntity> found = renovationRepository.findById(saved.getId());
        assertEquals("Adapter", found.orElseThrow().getName());
        assertTrue(renovationRepository.findAll().stream().anyMatch(r -> r.getId().equals(saved.getId())));
        renovationRepository.deleteById(saved.getId());
        assertFalse(renovationRepository.existsById(saved.getId()));
    }

    @Test
    void requestLoggingFilterLogsRequestAndStatus(CapturedOutput output) throws Exception {
        mvc.perform(get("/api/renovations/424242")).andExpect(status().isNotFound());
        assertTrue(output.getAll().contains("--> GET /api/renovations/424242"));
        assertTrue(output.getAll().contains("<-- GET /api/renovations/424242 404"));
    }
}
