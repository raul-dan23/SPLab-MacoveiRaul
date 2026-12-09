package com.example.reno.dto;

import com.example.reno.model.TaskStatus;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull TaskStatus status) {
}
