package com.example.reno.command;

import com.example.reno.dto.RenovationDto;

public class CreateRenovationCommand implements Command<RenovationDto> {
    private final CommandContext context;

    public CreateRenovationCommand(CommandContext context) {
        this.context = context;
    }

    @Override
    public RenovationDto execute() {
        return context.getService().create(context.getRequest());
    }
}
