package com.example.reno.visitor;

import java.util.IdentityHashMap;
import java.util.Map;

import com.example.reno.dto.TreeNodeDto;
import com.example.reno.model.Duration;
import com.example.reno.model.Element;
import com.example.reno.model.Expense;
import com.example.reno.model.Note;
import com.example.reno.model.Photo;
import com.example.reno.model.PhotoProxy;
import com.example.reno.model.Renovation;
import com.example.reno.model.Room;
import com.example.reno.model.Task;
import com.example.reno.model.Visitor;

// transforma Composite-ul intr-un arbore de DTO-uri pentru JSON; nu incarca pozele (PhotoProxy ramane lazy)
public class TreeDtoVisitor implements Visitor {
    private final Map<Element, TreeNodeDto> nodes = new IdentityHashMap<>();
    private TreeNodeDto root;

    public TreeNodeDto getRoot() {
        return root;
    }

    private void register(Element element, TreeNodeDto node) {
        nodes.put(element, node);
        TreeNodeDto parentNode = element.getParent() == null ? null : nodes.get(element.getParent());
        if (parentNode != null) {
            parentNode.getChildren().add(node);
        } else if (root == null) {
            root = node;
        }
    }

    @Override
    public void visit(Renovation renovation) {
        register(renovation, new TreeNodeDto(renovation.getId(), "RENOVATION", renovation.getName())
                .attr("budgetLimit", renovation.getBudgetLimit()));
    }

    @Override
    public void visit(Room room) {
        register(room, new TreeNodeDto(room.getId(), "ROOM", room.getName()).attr("areaSqm", room.getAreaSqm()));
    }

    @Override
    public void visit(Task task) {
        register(task, new TreeNodeDto(task.getId(), "TASK", task.getName())
                .attr("status", task.getStatus()).attr("priority", task.getPriority()));
    }

    @Override
    public void visit(Note note) {
        register(note, new TreeNodeDto(note.getId(), "NOTE", null)
                .attr("text", note.getText()).attr("style", note.getStyle()));
    }

    @Override
    public void visit(Photo photo) {
        register(photo, new TreeNodeDto(photo.getId(), "PHOTO", null).attr("url", photo.getUrl()));
    }

    @Override
    public void visit(PhotoProxy photoProxy) {
        register(photoProxy, new TreeNodeDto(photoProxy.getId(), "PHOTO", null).attr("url", photoProxy.getUrl()));
    }

    @Override
    public void visit(Expense expense) {
        register(expense, new TreeNodeDto(expense.getId(), "EXPENSE", null).attr("cost", expense.getCost()));
    }

    @Override
    public void visit(Duration duration) {
        register(duration, new TreeNodeDto(duration.getId(), "DURATION", null).attr("minutes", duration.getMinutes()));
    }
}
