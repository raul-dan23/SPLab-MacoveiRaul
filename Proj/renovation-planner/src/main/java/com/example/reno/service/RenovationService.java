package com.example.reno.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reno.builder.TreeBuilder;
import com.example.reno.dto.ItemDto;
import com.example.reno.dto.ItemRequest;
import com.example.reno.dto.RenovationDto;
import com.example.reno.dto.RenovationRequest;
import com.example.reno.dto.RoomDto;
import com.example.reno.dto.RoomRequest;
import com.example.reno.dto.SummaryDto;
import com.example.reno.dto.TaskDto;
import com.example.reno.dto.TaskRequest;
import com.example.reno.dto.TreeNodeDto;
import com.example.reno.entity.ItemEntity;
import com.example.reno.entity.RenovationEntity;
import com.example.reno.entity.RoomEntity;
import com.example.reno.entity.TaskEntity;
import com.example.reno.model.NoteStyle;
import com.example.reno.model.Priority;
import com.example.reno.model.Renovation;
import com.example.reno.model.TaskStatus;
import com.example.reno.repository.CrudRepository;
import com.example.reno.visitor.RenderVisitor;
import com.example.reno.visitor.SummaryVisitor;
import com.example.reno.visitor.TocVisitor;
import com.example.reno.visitor.TreeDtoVisitor;

// depinde doar de CrudRepository (Target), nu si de Spring Data
@Service
@Transactional
public class RenovationService {
    private final CrudRepository<RenovationEntity, Long> renovations;
    private final CrudRepository<RoomEntity, Long> rooms;
    private final CrudRepository<TaskEntity, Long> tasks;
    private final CrudRepository<ItemEntity, Long> items;
    private final TreeBuilder treeBuilder;

    public RenovationService(CrudRepository<RenovationEntity, Long> renovations,
            CrudRepository<RoomEntity, Long> rooms,
            CrudRepository<TaskEntity, Long> tasks,
            CrudRepository<ItemEntity, Long> items,
            TreeBuilder treeBuilder) {
        this.renovations = renovations;
        this.rooms = rooms;
        this.tasks = tasks;
        this.items = items;
        this.treeBuilder = treeBuilder;
    }

    // ---------- Renovation ----------

    @Transactional(readOnly = true)
    public List<RenovationDto> findAll() {
        return renovations.findAll().stream().map(RenovationService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public RenovationDto find(Long id) {
        return toDto(getRenovation(id));
    }

    public RenovationDto create(RenovationRequest request) {
        return toDto(renovations.save(new RenovationEntity(request.name(), request.budgetLimit())));
    }

    public RenovationDto update(Long id, RenovationRequest request) {
        RenovationEntity entity = getRenovation(id);
        entity.setName(request.name());
        entity.setBudgetLimit(request.budgetLimit());
        return toDto(renovations.save(entity));
    }

    public void deleteRenovation(Long id) {
        getRenovation(id);
        renovations.deleteById(id);
    }

    // ---------- view / summary (Composite + Visitor) ----------

    @Transactional(readOnly = true)
    public TreeNodeDto tree(Long id) {
        TreeDtoVisitor visitor = new TreeDtoVisitor();
        composite(id).accept(visitor);
        return visitor.getRoot();
    }

    @Transactional(readOnly = true)
    public SummaryDto summary(Long id) {
        SummaryVisitor visitor = new SummaryVisitor();
        composite(id).accept(visitor);
        return visitor.getSummary();
    }

    @Transactional(readOnly = true)
    public List<String> toc(Long id) {
        TocVisitor visitor = new TocVisitor();
        composite(id).accept(visitor);
        return visitor.getEntries();
    }

    @Transactional(readOnly = true)
    public String render(Long id) {
        RenderVisitor visitor = new RenderVisitor();
        composite(id).accept(visitor);
        return visitor.getResult();
    }

    private Renovation composite(Long id) {
        return treeBuilder.build(getRenovation(id));
    }

    // ---------- Room ----------

    public RoomDto addRoom(Long renovationId, RoomRequest request) {
        RenovationEntity renovation = getRenovation(renovationId);
        return toDto(rooms.save(new RoomEntity(request.name(), request.areaSqm(), renovation)));
    }

    public void deleteRoom(Long id) {
        getRoom(id);
        rooms.deleteById(id);
    }

    // ---------- Task ----------

    public TaskDto addTask(Long roomId, TaskRequest request) {
        RoomEntity room = getRoom(roomId);
        TaskStatus status = request.status() == null ? TaskStatus.TODO : request.status();
        Priority priority = request.priority() == null ? Priority.MEDIUM : request.priority();
        return toDto(tasks.save(new TaskEntity(request.title(), status, priority, room)));
    }

    public TaskDto updateStatus(Long taskId, TaskStatus status) {
        TaskEntity task = getTask(taskId);
        task.setStatus(status);
        return toDto(tasks.save(task));
    }

    public void deleteTask(Long id) {
        getTask(id);
        tasks.deleteById(id);
    }

    // ---------- Item ----------

    public ItemDto addItem(Long taskId, ItemRequest request) {
        TaskEntity task = getTask(taskId);
        ItemEntity item = switch (request.type()) {
            case NOTE -> {
                require(request.text() != null && !request.text().isBlank(), "NOTE requires a non-blank 'text'");
                yield ItemEntity.note(request.text(), request.style() == null ? NoteStyle.PLAIN : request.style(), task);
            }
            case PHOTO -> {
                require(request.url() != null && !request.url().isBlank(), "PHOTO requires a non-blank 'url'");
                yield ItemEntity.photo(request.url(), task);
            }
            case EXPENSE -> {
                require(request.cost() != null && request.cost().compareTo(BigDecimal.ZERO) >= 0,
                        "EXPENSE requires a 'cost' >= 0");
                yield ItemEntity.expense(request.cost(), task);
            }
            case DURATION -> {
                require(request.minutes() != null && request.minutes() > 0, "DURATION requires 'minutes' > 0");
                yield ItemEntity.duration(request.minutes(), task);
            }
        };
        return toDto(items.save(item));
    }

    public void deleteItem(Long id) {
        if (!items.existsById(id)) {
            throw new NoSuchElementException("Item " + id + " not found");
        }
        items.deleteById(id);
    }

    // ---------- helpers ----------

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    private RenovationEntity getRenovation(Long id) {
        return renovations.findById(id).orElseThrow(() -> new NoSuchElementException("Renovation " + id + " not found"));
    }

    private RoomEntity getRoom(Long id) {
        return rooms.findById(id).orElseThrow(() -> new NoSuchElementException("Room " + id + " not found"));
    }

    private TaskEntity getTask(Long id) {
        return tasks.findById(id).orElseThrow(() -> new NoSuchElementException("Task " + id + " not found"));
    }

    static RenovationDto toDto(RenovationEntity e) {
        return new RenovationDto(e.getId(), e.getName(), e.getBudgetLimit());
    }

    static RoomDto toDto(RoomEntity e) {
        return new RoomDto(e.getId(), e.getName(), e.getAreaSqm(), e.getRenovation().getId());
    }

    static TaskDto toDto(TaskEntity e) {
        return new TaskDto(e.getId(), e.getTitle(), e.getStatus(), e.getPriority(), e.getRoom().getId());
    }

    static ItemDto toDto(ItemEntity e) {
        return new ItemDto(e.getId(), e.getType(), e.getText(), e.getNoteStyle(), e.getUrl(), e.getCost(),
                e.getMinutes(), e.getTask().getId());
    }
}
