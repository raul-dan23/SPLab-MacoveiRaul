package com.example.reno.dto;

import java.math.BigDecimal;

public record RenovationDto(Long id, String name, BigDecimal budgetLimit) {
}
