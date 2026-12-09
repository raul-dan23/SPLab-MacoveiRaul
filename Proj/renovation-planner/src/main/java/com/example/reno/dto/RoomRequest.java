package com.example.reno.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record RoomRequest(@NotBlank String name, @Positive double areaSqm) {
}
