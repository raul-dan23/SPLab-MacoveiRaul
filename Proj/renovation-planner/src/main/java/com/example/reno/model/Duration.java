package com.example.reno.model;

public class Duration extends Leaf {
    private final int minutes;

    public Duration(int minutes) {
        this.minutes = minutes;
    }

    public int getMinutes() {
        return minutes;
    }

    @Override
    public String render() {
        return "Duration: " + minutes + " min";
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "Duration";
    }
}
