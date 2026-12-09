package com.example.reno.model;

public class UpperNote implements NoteStrategy {
    @Override
    public String render(String text) {
        return text.toUpperCase();
    }
}
