package com.example.reno.dto;

import com.example.reno.model.Priority;
import com.example.reno.model.TaskStatus;

public record TaskDto(Long id, String title, TaskStatus status, Priority priority, Long roomId) {
}
