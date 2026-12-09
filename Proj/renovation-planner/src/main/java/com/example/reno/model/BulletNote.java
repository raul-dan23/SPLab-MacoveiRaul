package com.example.reno.model;

public class BulletNote implements NoteStrategy {
    @Override
    public String render(String text) {
        return "• " + text;
    }
}
