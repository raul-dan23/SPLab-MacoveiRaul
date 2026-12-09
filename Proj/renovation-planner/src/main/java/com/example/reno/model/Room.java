package com.example.reno.model;

public class Room extends Section {
    private final double areaSqm;

    public Room(String name, double areaSqm) {
        super(name);
        this.areaSqm = areaSqm;
    }

    public double getAreaSqm() {
        return areaSqm;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        acceptChildren(visitor);
    }
}
