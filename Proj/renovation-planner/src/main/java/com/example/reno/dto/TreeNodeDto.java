package com.example.reno.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

// nod generic al arborelui: tip, nume, atribute specifice tipului si copii
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TreeNodeDto {
    private final Long id;
    private final String type;
    private final String name;
    private final Map<String, Object> attributes = new LinkedHashMap<>();
    private final List<TreeNodeDto> children = new ArrayList<>();

    public TreeNodeDto(Long id, String type, String name) {
        this.id = id;
        this.type = type;
        this.name = name;
    }

    public TreeNodeDto attr(String key, Object value) {
        attributes.put(key, value);
        return this;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public List<TreeNodeDto> getChildren() {
        return children;
    }
}
