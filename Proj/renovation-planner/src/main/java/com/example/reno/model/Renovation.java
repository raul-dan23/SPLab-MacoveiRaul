package com.example.reno.model;

import java.math.BigDecimal;

public class Renovation extends Section {
    private final BigDecimal budgetLimit;

    public Renovation(String name, BigDecimal budgetLimit) {
        super(name);
        this.budgetLimit = budgetLimit;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        acceptChildren(visitor);
    }
}
