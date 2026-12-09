package com.example.reno.dto;

import java.math.BigDecimal;

import com.example.reno.model.TaskStatus;

public record TaskSummaryDto(Long id, String title, TaskStatus status, BigDecimal cost, double hours, double progressPercent) {
}
