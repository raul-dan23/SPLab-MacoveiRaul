package com.example.reno.visitor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.reno.dto.RoomSummaryDto;
import com.example.reno.dto.SummaryDto;
import com.example.reno.dto.TaskSummaryDto;
import com.example.reno.model.Duration;
import com.example.reno.model.Element;
import com.example.reno.model.Expense;
import com.example.reno.model.Note;
import com.example.reno.model.Photo;
import com.example.reno.model.PhotoProxy;
import com.example.reno.model.Renovation;
import com.example.reno.model.Room;
import com.example.reno.model.Section;
import com.example.reno.model.Task;
import com.example.reno.model.TaskStatus;
import com.example.reno.model.Visitor;

// calculeaza cost, ore si progres pe task / camera / proiect; nu randeaza nimic, deci PhotoProxy nu se incarca
public class SummaryVisitor implements Visitor {
    private Renovation renovation;
    private final Map<Section, BigDecimal> cost = new HashMap<>();
    private final Map<Section, Integer> minutes = new HashMap<>();
    private final Map<Section, Integer> tasksTotal = new HashMap<>();
    private final Map<Section, Integer> tasksDone = new HashMap<>();
    private final Map<Room, List<Task>> tasksByRoom = new LinkedHashMap<>();

    // adauga valoarea pe toti stramosii elementului (task, camera, renovare)
    private void addToAncestors(Element element, BigDecimal costDelta, int minutesDelta) {
        for (Section s = element.getParent(); s != null; s = s.getParent()) {
            cost.merge(s, costDelta, BigDecimal::add);
            minutes.merge(s, minutesDelta, Integer::sum);
        }
    }

    @Override
    public void visit(Renovation renovation) {
        this.renovation = renovation;
    }

    @Override
    public void visit(Room room) {
        tasksByRoom.put(room, new ArrayList<>());
    }

    @Override
    public void visit(Task task) {
        tasksByRoom.get(task.getParent()).add(task);
        for (Section s = task.getParent(); s != null; s = s.getParent()) {
            tasksTotal.merge(s, 1, Integer::sum);
            if (task.getStatus() == TaskStatus.DONE) {
                tasksDone.merge(s, 1, Integer::sum);
            }
        }
    }

    @Override
    public void visit(Expense expense) {
        addToAncestors(expense, expense.getCost(), 0);
    }

    @Override
    public void visit(Duration duration) {
        addToAncestors(duration, BigDecimal.ZERO, duration.getMinutes());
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

    private BigDecimal costOf(Section s) {
        return cost.getOrDefault(s, BigDecimal.ZERO);
    }

    private double hoursOf(Section s) {
        return BigDecimal.valueOf(minutes.getOrDefault(s, 0)).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP).doubleValue();
    }

    private double progressOf(Section s) {
        int total = tasksTotal.getOrDefault(s, 0);
        if (total == 0) {
            return 0;
        }
        return BigDecimal.valueOf(tasksDone.getOrDefault(s, 0) * 100.0 / total).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private TaskSummaryDto taskSummary(Task t) {
        return new TaskSummaryDto(t.getId(), t.getName(), t.getStatus(), costOf(t), hoursOf(t),
                t.getStatus() == TaskStatus.DONE ? 100 : 0);
    }

    public SummaryDto getSummary() {
        List<RoomSummaryDto> rooms = new ArrayList<>();
        List<TaskSummaryDto> allTasks = new ArrayList<>();
        tasksByRoom.forEach((room, tasks) -> {
            List<TaskSummaryDto> taskDtos = tasks.stream().map(this::taskSummary).toList();
            allTasks.addAll(taskDtos);
            rooms.add(new RoomSummaryDto(room.getId(), room.getName(), costOf(room), hoursOf(room), progressOf(room), taskDtos));
        });
        List<TaskSummaryDto> top3 = allTasks.stream()
                .sorted(Comparator.comparing(TaskSummaryDto::cost).reversed().thenComparing(TaskSummaryDto::title))
                .limit(3).toList();

        BigDecimal total = costOf(renovation);
        BigDecimal budget = renovation.getBudgetLimit();
        boolean over = budget != null && total.compareTo(budget) > 0;
        String alert = over ? "Over budget by " + total.subtract(budget).toPlainString() + " RON" : null;
        return new SummaryDto(renovation.getId(), renovation.getName(), total, budget, over, alert,
                hoursOf(renovation), progressOf(renovation), rooms, top3);
    }
}
