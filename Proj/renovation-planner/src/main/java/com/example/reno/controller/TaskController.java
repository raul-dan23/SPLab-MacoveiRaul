package com.example.reno.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reno.dto.ItemDto;
import com.example.reno.dto.ItemRequest;
import com.example.reno.dto.StatusRequest;
import com.example.reno.dto.TaskDto;
import com.example.reno.service.RenovationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final RenovationService service;

    public TaskController(RenovationService service) {
        this.service = service;
    }

    @PutMapping("/{id}/status")
    public TaskDto updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ItemDto> addItem(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        ItemDto created = service.addItem(id, request);
        return ResponseEntity.created(URI.create("/api/items/" + created.id())).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
