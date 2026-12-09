package com.example.reno.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "rooms")
public class RoomEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private double areaSqm;

    @ManyToOne(optional = false)
    @JoinColumn(name = "renovation_id")
    private RenovationEntity renovation;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<TaskEntity> tasks = new ArrayList<>();

    protected RoomEntity() {
    }

    public RoomEntity(String name, double areaSqm, RenovationEntity renovation) {
        this.name = name;
        this.areaSqm = areaSqm;
        this.renovation = renovation;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getAreaSqm() {
        return areaSqm;
    }

    public RenovationEntity getRenovation() {
        return renovation;
    }

    public List<TaskEntity> getTasks() {
        return tasks;
    }
}
