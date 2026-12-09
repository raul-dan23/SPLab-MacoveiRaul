package com.example.reno.model;

// VISITOR: cate un visit() pentru fiecare tip concret din arbore
public interface Visitor {
    void visit(Renovation renovation);

    void visit(Room room);

    void visit(Task task);

    void visit(Note note);

    void visit(Photo photo);

    void visit(PhotoProxy photoProxy);

    void visit(Expense expense);

    void visit(Duration duration);
}
