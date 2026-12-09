package com.example.reno.dto;

import com.example.reno.model.Priority;
import com.example.reno.model.TaskStatus;

import jakarta.validation.constraints.NotBlank;

// status si priority sunt optionale: implicit TODO si MEDIUM
public record TaskRequest(@NotBlank String title, TaskStatus status, Priority priority) {
}
