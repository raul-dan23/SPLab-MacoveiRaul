package com.example.reno.visitor;

import com.example.reno.model.Duration;
import com.example.reno.model.Element;
import com.example.reno.model.Expense;
import com.example.reno.model.Leaf;
import com.example.reno.model.Note;
import com.example.reno.model.Photo;
import com.example.reno.model.PhotoProxy;
import com.example.reno.model.Renovation;
import com.example.reno.model.Room;
import com.example.reno.model.Task;
import com.example.reno.model.Visitor;

// randeaza arborele ca text indentat; la PhotoProxy chiar avem nevoie de poza, deci se incarca (o data)
public class RenderVisitor implements Visitor {
    private final StringBuilder out = new StringBuilder();

    public String getResult() {
        return out.toString();
    }

    private void line(Element element, String text) {
        int depth = 0;
        for (Element p = element.getParent(); p != null; p = p.getParent()) {
            depth++;
        }
        out.append("  ".repeat(depth)).append(text).append('\n');
    }

    private void leaf(Leaf leaf) {
        line(leaf, "- " + leaf.render());
    }

    @Override
    public void visit(Renovation renovation) {
        String budget = renovation.getBudgetLimit() == null ? "" : " (budget " + renovation.getBudgetLimit().toPlainString() + " RON)";
        line(renovation, "Renovation: " + renovation.getName() + budget);
    }

    @Override
    public void visit(Room room) {
        line(room, "Room: " + room.getName() + " (" + room.getAreaSqm() + " sqm)");
    }

    @Override
    public void visit(Task task) {
        line(task, "Task: " + task.getName() + " [" + task.getStatus() + ", " + task.getPriority() + "]");
    }

    @Override
    public void visit(Note note) {
        leaf(note);
    }

    @Override
    public void visit(Photo photo) {
        leaf(photo);
    }

    @Override
    public void visit(PhotoProxy photoProxy) {
        leaf(photoProxy);
    }

    @Override
    public void visit(Expense expense) {
        leaf(expense);
    }

    @Override
    public void visit(Duration duration) {
        leaf(duration);
    }
}
