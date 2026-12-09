package com.example.reno.dto;

import java.math.BigDecimal;

import com.example.reno.entity.ItemType;
import com.example.reno.model.NoteStyle;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ItemDto(Long id, ItemType type, String text, NoteStyle style, String url, BigDecimal cost,
        Integer minutes, Long taskId) {
}
