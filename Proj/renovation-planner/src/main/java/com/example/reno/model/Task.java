package com.example.reno.model;

public class Task extends Section {
    private final TaskStatus status;
    private final Priority priority;

    public Task(String title, TaskStatus status, Priority priority) {
        super(title);
        this.status = status;
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        acceptChildren(visitor);
    }
}
