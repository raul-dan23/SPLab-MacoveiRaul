package com.example.reno.dto;

import java.math.BigDecimal;
import java.util.List;

public record RoomSummaryDto(Long id, String name, BigDecimal cost, double hours, double progressPercent,
        List<TaskSummaryDto> tasks) {
}
