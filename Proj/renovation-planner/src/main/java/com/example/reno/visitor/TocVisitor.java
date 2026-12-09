package com.example.reno.visitor;

import java.util.ArrayList;
import java.util.List;

import com.example.reno.model.Duration;
import com.example.reno.model.Expense;
import com.example.reno.model.Note;
import com.example.reno.model.Photo;
import com.example.reno.model.PhotoProxy;
import com.example.reno.model.Renovation;
import com.example.reno.model.Room;
import com.example.reno.model.Task;
import com.example.reno.model.Visitor;

// cuprins numerotat: camere (1., 2.) si task-uri (1.1, 1.2); items-urile nu apar
public class TocVisitor implements Visitor {
    private final List<String> entries = new ArrayList<>();
    private int roomNo;
    private int taskNo;

    public List<String> getEntries() {
        return entries;
    }

    @Override
    public void visit(Renovation renovation) {
        entries.add(renovation.getName());
    }

    @Override
    public void visit(Room room) {
        roomNo++;
        taskNo = 0;
        entries.add(roomNo + ". " + room.getName());
    }

    @Override
    public void visit(Task task) {
        taskNo++;
        entries.add(roomNo + "." + taskNo + " " + task.getName() + " [" + task.getStatus() + "]");
    }

    @Override
    public void visit(Note note) {
    }

    @Override
    public void visit(Photo photo) {
    }

    @Override
    public void visit(PhotoProxy photoProxy) {
    }

    @Override
    public void visit(Expense expense) {
    }

    @Override
    public void visit(Duration duration) {
    }
}
