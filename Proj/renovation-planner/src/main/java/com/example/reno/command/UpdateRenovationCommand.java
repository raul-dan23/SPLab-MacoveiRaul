package com.example.reno.command;

import com.example.reno.dto.RenovationDto;

public class UpdateRenovationCommand implements Command<RenovationDto> {
    private final CommandContext context;

    public UpdateRenovationCommand(CommandContext context) {
        this.context = context;
    }

    @Override
    public RenovationDto execute() {
        return context.getService().update(context.getId(), context.getRequest());
    }
}
