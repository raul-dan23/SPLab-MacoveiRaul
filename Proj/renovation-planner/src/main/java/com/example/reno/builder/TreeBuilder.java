package com.example.reno.builder;

import org.springframework.stereotype.Component;

import com.example.reno.entity.ItemEntity;
import com.example.reno.entity.RenovationEntity;
import com.example.reno.entity.RoomEntity;
import com.example.reno.entity.TaskEntity;
import com.example.reno.model.Duration;
import com.example.reno.model.Element;
import com.example.reno.model.Expense;
import com.example.reno.model.Note;
import com.example.reno.model.PhotoProxy;
import com.example.reno.model.Renovation;
import com.example.reno.model.Room;
import com.example.reno.model.Task;

// construieste arborele Composite (model/) din entitatile JPA; pozele devin PhotoProxy (lazy)
@Component
public class TreeBuilder {

    public Renovation build(RenovationEntity entity) {
        Renovation renovation = new Renovation(entity.getName(), entity.getBudgetLimit());
        renovation.setId(entity.getId());
        for (RoomEntity roomEntity : entity.getRooms()) {
            Room room = new Room(roomEntity.getName(), roomEntity.getAreaSqm());
            room.setId(roomEntity.getId());
            renovation.add(room);
            for (TaskEntity taskEntity : roomEntity.getTasks()) {
                Task task = new Task(taskEntity.getTitle(), taskEntity.getStatus(), taskEntity.getPriority());
                task.setId(taskEntity.getId());
                room.add(task);
                for (ItemEntity itemEntity : taskEntity.getItems()) {
                    Element item = toElement(itemEntity);
                    item.setId(itemEntity.getId());
                    task.add(item);
                }
            }
        }
        return renovation;
    }

    private Element toElement(ItemEntity item) {
        return switch (item.getType()) {
            case NOTE -> new Note(item.getText(), item.getNoteStyle());
            case PHOTO -> new PhotoProxy(item.getUrl());
            case EXPENSE -> new Expense(item.getCost());
            case DURATION -> new Duration(item.getMinutes());
        };
    }
}
