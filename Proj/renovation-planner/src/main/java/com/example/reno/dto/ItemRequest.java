package com.example.reno.dto;

import java.math.BigDecimal;

import com.example.reno.entity.ItemType;
import com.example.reno.model.NoteStyle;

import jakarta.validation.constraints.NotNull;

// campurile necesare depind de tip: NOTE -> text (+style), PHOTO -> url, EXPENSE -> cost, DURATION -> minutes
public record ItemRequest(@NotNull ItemType type, String text, NoteStyle style, String url, BigDecimal cost,
        Integer minutes) {
}
