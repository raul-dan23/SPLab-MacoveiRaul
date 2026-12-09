package com.example.reno.entity;

import java.math.BigDecimal;

import com.example.reno.model.NoteStyle;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// un singur tabel pentru toate tipurile de item; coloanele nefolosite de un tip raman null
@Entity
@Table(name = "items")
public class ItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemType type;

    private String text;

    @Enumerated(EnumType.STRING)
    private NoteStyle noteStyle;

    private String url;

    @Column(precision = 12, scale = 2)
    private BigDecimal cost;

    private Integer minutes;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_id")
    private TaskEntity task;

    protected ItemEntity() {
    }

    private ItemEntity(ItemType type, TaskEntity task) {
        this.type = type;
        this.task = task;
    }

    public static ItemEntity note(String text, NoteStyle style, TaskEntity task) {
        ItemEntity e = new ItemEntity(ItemType.NOTE, task);
        e.text = text;
        e.noteStyle = style;
        return e;
    }

    public static ItemEntity photo(String url, TaskEntity task) {
        ItemEntity e = new ItemEntity(ItemType.PHOTO, task);
        e.url = url;
        return e;
    }

    public static ItemEntity expense(BigDecimal cost, TaskEntity task) {
        ItemEntity e = new ItemEntity(ItemType.EXPENSE, task);
        e.cost = cost;
        return e;
    }

    public static ItemEntity duration(int minutes, TaskEntity task) {
        ItemEntity e = new ItemEntity(ItemType.DURATION, task);
        e.minutes = minutes;
        return e;
    }

    public Long getId() {
        return id;
    }

    public ItemType getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public NoteStyle getNoteStyle() {
        return noteStyle;
    }

    public String getUrl() {
        return url;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public TaskEntity getTask() {
        return task;
    }
}
