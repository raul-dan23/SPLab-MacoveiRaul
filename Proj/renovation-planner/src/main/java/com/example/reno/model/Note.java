package com.example.reno.model;

public class Note extends Leaf {
    private final String text;
    private final NoteStyle style;
    private final NoteStrategy strategy;

    public Note(String text, NoteStyle style) {
        this.text = text;
        this.style = style;
        this.strategy = NoteStrategy.of(style);
    }

    public String getText() {
        return text;
    }

    public NoteStyle getStyle() {
        return style;
    }

    // delega strategiei
    @Override
    public String render() {
        return strategy.render(text);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "Note";
    }
}
