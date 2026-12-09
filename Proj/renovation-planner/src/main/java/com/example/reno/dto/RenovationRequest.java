package com.example.reno.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record RenovationRequest(@NotBlank String name, @NotNull @PositiveOrZero BigDecimal budgetLimit) {
}
