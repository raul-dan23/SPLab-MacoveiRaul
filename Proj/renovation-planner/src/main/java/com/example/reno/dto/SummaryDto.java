package com.example.reno.dto;

import java.math.BigDecimal;
import java.util.List;

// sumarul unei renovari: totaluri, alerta de buget, camere si top 3 task-uri dupa cost
public record SummaryDto(Long renovationId, String name, BigDecimal totalCost, BigDecimal budgetLimit,
        boolean overBudget, String alert, double totalHours, double progressPercent,
        List<RoomSummaryDto> rooms, List<TaskSummaryDto> topTasksByCost) {
}
