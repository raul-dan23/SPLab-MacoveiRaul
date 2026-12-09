package com.example.reno.model;

import java.math.BigDecimal;

public class Expense extends Leaf {
    private final BigDecimal cost;

    public Expense(BigDecimal cost) {
        this.cost = cost;
    }

    public BigDecimal getCost() {
        return cost;
    }

    @Override
    public String render() {
        return "Expense: " + cost.toPlainString() + " RON";
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "Expense";
    }
}
