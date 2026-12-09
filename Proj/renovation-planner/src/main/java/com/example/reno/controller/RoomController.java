package com.example.reno.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reno.dto.TaskDto;
import com.example.reno.dto.TaskRequest;
import com.example.reno.service.RenovationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RenovationService service;

    public RoomController(RenovationService service) {
        this.service = service;
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<TaskDto> addTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        TaskDto created = service.addTask(id, request);
        return ResponseEntity.created(URI.create("/api/tasks/" + created.id())).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
}
