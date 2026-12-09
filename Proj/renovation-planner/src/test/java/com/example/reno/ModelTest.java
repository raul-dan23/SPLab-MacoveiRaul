package com.example.reno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.reno.dto.SummaryDto;
import com.example.reno.dto.TreeNodeDto;
import com.example.reno.model.Duration;
import com.example.reno.model.Expense;
import com.example.reno.model.Note;
import com.example.reno.model.NoteStyle;
import com.example.reno.model.PhotoProxy;
import com.example.reno.model.Priority;
import com.example.reno.model.Renovation;
import com.example.reno.model.Room;
import com.example.reno.model.Task;
import com.example.reno.model.TaskStatus;
import com.example.reno.visitor.RenderVisitor;
import com.example.reno.visitor.SummaryVisitor;
import com.example.reno.visitor.TocVisitor;
import com.example.reno.visitor.TreeDtoVisitor;

class ModelTest {
    Renovation renovation;
    Room kitchen;
    Room bath;
    Task paint;
    Task tiles;
    Task plumbing;
    PhotoProxy proxy;

    @BeforeEach
    void setUp() {
        renovation = new Renovation("Apartament", new BigDecimal("1000"));
        kitchen = new Room("Bucatarie", 12.5);
        bath = new Room("Baie", 6);
        renovation.add(kitchen);
        renovation.add(bath);

        paint = new Task("Zugravit", TaskStatus.DONE, Priority.LOW);
        tiles = new Task("Faianta", TaskStatus.IN_PROGRESS, Priority.HIGH);
        plumbing = new Task("Instalatii", TaskStatus.TODO, Priority.MEDIUM);
        kitchen.add(paint);
        kitchen.add(tiles);
        bath.add(plumbing);

        paint.add(new Expense(new BigDecimal("300")));
        paint.add(new Duration(120));
        tiles.add(new Expense(new BigDecimal("500.50")));
        tiles.add(new Duration(90));
        proxy = new PhotoProxy("http://img/kitchen.jpg");
        tiles.add(proxy);
        tiles.add(new Note("verifica nivelul", NoteStyle.BULLET));
        plumbing.add(new Expense(new BigDecimal("400")));
        plumbing.add(new Duration(30));
    }

    @Test
    void summaryComputesCostHoursAndProgress() {
        SummaryVisitor v = new SummaryVisitor();
        renovation.accept(v);
        SummaryDto s = v.getSummary();

        assertEquals(0, new BigDecimal("1200.50").compareTo(s.totalCost()));
        assertEquals(4.0, s.totalHours());                  // 240 min
        assertEquals(33.3, s.progressPercent());            // 1 din 3 task-uri DONE
        assertEquals(0, new BigDecimal("800.50").compareTo(s.rooms().get(0).cost()));
        assertEquals(50.0, s.rooms().get(0).progressPercent());
        assertEquals(0.0, s.rooms().get(1).progressPercent());
        assertEquals(0, new BigDecimal("400").compareTo(s.rooms().get(1).cost()));
    }

    @Test
    void summaryRaisesBudgetAlertAndListsTopThreeByCost() {
        SummaryVisitor v = new SummaryVisitor();
        renovation.accept(v);
        SummaryDto s = v.getSummary();

        assertTrue(s.overBudget());
        assertEquals("Over budget by 200.50 RON", s.alert());
        assertEquals(List.of("Faianta", "Instalatii", "Zugravit"),
                s.topTasksByCost().stream().map(t -> t.title()).toList());
    }

    @Test
    void noAlertWhenUnderBudget() {
        Renovation r = new Renovation("Mic", new BigDecimal("5000"));
        Room room = new Room("Hol", 4);
        Task t = new Task("Zugravit", TaskStatus.TODO, Priority.LOW);
        r.add(room);
        room.add(t);
        t.add(new Expense(new BigDecimal("100")));
        SummaryVisitor v = new SummaryVisitor();
        r.accept(v);
        assertFalse(v.getSummary().overBudget());
        assertNull(v.getSummary().alert());
    }

    @Test
    void proxyIsNotLoadedBySummaryTocOrTree() {
        renovation.accept(new SummaryVisitor());
        renovation.accept(new TocVisitor());
        renovation.accept(new TreeDtoVisitor());
        assertFalse(proxy.isLoaded());
    }

    @Test
    void proxyLoadsOnRenderOnlyOnceAndIsCached() {
        long t0 = System.currentTimeMillis();
        proxy.render();
        long first = System.currentTimeMillis() - t0;
        assertTrue(proxy.isLoaded());
        assertTrue(first >= 450, "prima randare trebuie sa dureze ~500 ms, a durat " + first);

        t0 = System.currentTimeMillis();
        proxy.render();
        assertTrue(System.currentTimeMillis() - t0 < 200, "a doua randare foloseste cache-ul");
    }

    @Test
    void noteStrategiesRenderDifferently() {
        assertEquals("ceva text", new Note("ceva text", NoteStyle.PLAIN).render());
        assertEquals("CEVA TEXT", new Note("ceva text", NoteStyle.UPPER).render());
        assertEquals("• ceva text", new Note("ceva text", NoteStyle.BULLET).render());
    }

    @Test
    void leavesRejectChildren() {
        Duration d = new Duration(5);
        assertThrows(UnsupportedOperationException.class, () -> d.add(new Duration(1)));
        assertThrows(UnsupportedOperationException.class, () -> d.remove(new Duration(1)));
        assertThrows(UnsupportedOperationException.class, () -> d.get(0));
        assertThrows(UnsupportedOperationException.class, () -> proxy.add(new Duration(1)));
    }

    @Test
    void elementCannotHaveTwoParents() {
        assertThrows(IllegalStateException.class, () -> bath.add(paint));
        kitchen.remove(paint);
        assertNull(paint.getParent());
        bath.add(paint);
        assertSame(bath, paint.getParent());
    }

    @Test
    void tocNumbersRoomsAndTasks() {
        TocVisitor v = new TocVisitor();
        renovation.accept(v);
        assertEquals(List.of("Apartament", "1. Bucatarie", "1.1 Zugravit [DONE]", "1.2 Faianta [IN_PROGRESS]",
                "2. Baie", "2.1 Instalatii [TODO]"), v.getEntries());
    }

    @Test
    void treeDtoMirrorsStructure() {
        TreeDtoVisitor v = new TreeDtoVisitor();
        renovation.accept(v);
        TreeNodeDto root = v.getRoot();
        assertEquals("RENOVATION", root.getType());
        assertEquals(2, root.getChildren().size());
        TreeNodeDto tilesNode = root.getChildren().get(0).getChildren().get(1);
        assertEquals("Faianta", tilesNode.getName());
        assertEquals(4, tilesNode.getChildren().size());
        assertEquals("PHOTO", tilesNode.getChildren().get(2).getType());
    }

    @Test
    void renderVisitorIndentsByDepth() {
        Renovation r = new Renovation("R", new BigDecimal("10"));
        Room room = new Room("Hol", 4);
        Task t = new Task("T", TaskStatus.TODO, Priority.LOW);
        r.add(room);
        room.add(t);
        t.add(new Note("abc", NoteStyle.UPPER));
        RenderVisitor v = new RenderVisitor();
        r.accept(v);
        String[] lines = v.getResult().split("\n");
        assertEquals("Renovation: R (budget 10 RON)", lines[0]);
        assertEquals("  Room: Hol (4.0 sqm)", lines[1]);
        assertEquals("    Task: T [TODO, LOW]", lines[2]);
        assertEquals("      - ABC", lines[3]);
    }
}
