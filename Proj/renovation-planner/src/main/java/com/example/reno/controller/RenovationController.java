package com.example.reno.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reno.command.CommandContext;
import com.example.reno.command.CommandInvoker;
import com.example.reno.command.CreateRenovationCommand;
import com.example.reno.command.DeleteRenovationCommand;
import com.example.reno.command.GetAllRenovationsCommand;
import com.example.reno.command.GetRenovationByIdCommand;
import com.example.reno.command.UpdateRenovationCommand;
import com.example.reno.dto.RenovationDto;
import com.example.reno.dto.RenovationRequest;
import com.example.reno.dto.RoomDto;
import com.example.reno.dto.RoomRequest;
import com.example.reno.dto.SummaryDto;
import com.example.reno.dto.TreeNodeDto;
import com.example.reno.service.RenovationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/renovations")
public class RenovationController {
    private final RenovationService service;
    private final CommandInvoker invoker;

    public RenovationController(RenovationService service, CommandInvoker invoker) {
        this.service = service;
        this.invoker = invoker;
    }

    // CRUD-ul pe Renovation trece prin Command: controllerul (clientul) construieste comanda, invoker-ul o executa
    @GetMapping
    public List<RenovationDto> getAll() {
        return invoker.execute(new GetAllRenovationsCommand(new CommandContext(service)));
    }

    @GetMapping("/{id}")
    public RenovationDto getById(@PathVariable Long id) {
        return invoker.execute(new GetRenovationByIdCommand(new CommandContext(service, id)));
    }

    @PostMapping
    public ResponseEntity<RenovationDto> create(@Valid @RequestBody RenovationRequest request) {
        RenovationDto created = invoker.execute(new CreateRenovationCommand(new CommandContext(service, request)));
        return ResponseEntity.created(URI.create("/api/renovations/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public RenovationDto update(@PathVariable Long id, @Valid @RequestBody RenovationRequest request) {
        return invoker.execute(new UpdateRenovationCommand(new CommandContext(service, id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        invoker.execute(new DeleteRenovationCommand(new CommandContext(service, id)));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tree")
    public TreeNodeDto tree(@PathVariable Long id) {
        return service.tree(id);
    }

    @GetMapping("/{id}/summary")
    public SummaryDto summary(@PathVariable Long id) {
        return service.summary(id);
    }

    @GetMapping("/{id}/toc")
    public List<String> toc(@PathVariable Long id) {
        return service.toc(id);
    }

    @GetMapping(value = "/{id}/render", produces = MediaType.TEXT_PLAIN_VALUE)
    public String render(@PathVariable Long id) {
        return service.render(id);
    }

    @PostMapping("/{id}/rooms")
    public ResponseEntity<RoomDto> addRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        RoomDto created = service.addRoom(id, request);
        return ResponseEntity.created(URI.create("/api/rooms/" + created.id())).body(created);
    }
}
