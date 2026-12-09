package com.example.reno.command;

import java.util.List;

import com.example.reno.dto.RenovationDto;

public class GetAllRenovationsCommand implements Command<List<RenovationDto>> {
    private final CommandContext context;

    public GetAllRenovationsCommand(CommandContext context) {
        this.context = context;
    }

    @Override
    public List<RenovationDto> execute() {
        return context.getService().findAll();
    }
}
