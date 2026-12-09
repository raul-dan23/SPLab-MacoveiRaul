package com.example.reno.model;

// STRATEGY: algoritmul de randare a unei notite, schimbabil fara a modifica Note
public interface NoteStrategy {

    String render(String text);

    static NoteStrategy of(NoteStyle style) {
        return switch (style) {
            case PLAIN -> new PlainNote();
            case UPPER -> new UpperNote();
            case BULLET -> new BulletNote();
        };
    }
}
