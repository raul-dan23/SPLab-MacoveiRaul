package com.example.reno.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

// entitatile JPA sunt separate de modelul Composite (model/); TreeBuilder face legatura
@Entity
@Table(name = "renovations")
public class RenovationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(precision = 12, scale = 2)
    private BigDecimal budgetLimit;

    @OneToMany(mappedBy = "renovation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<RoomEntity> rooms = new ArrayList<>();

    protected RenovationEntity() {
    }

    public RenovationEntity(String name, BigDecimal budgetLimit) {
        this.name = name;
        this.budgetLimit = budgetLimit;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    public void setBudgetLimit(BigDecimal budgetLimit) {
        this.budgetLimit = budgetLimit;
    }

    public List<RoomEntity> getRooms() {
        return rooms;
    }
}
