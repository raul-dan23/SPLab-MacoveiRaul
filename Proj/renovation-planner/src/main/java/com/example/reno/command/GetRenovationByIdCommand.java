package com.example.reno.command;

import com.example.reno.dto.RenovationDto;

public class GetRenovationByIdCommand implements Command<RenovationDto> {
    private final CommandContext context;

    public GetRenovationByIdCommand(CommandContext context) {
        this.context = context;
    }

    @Override
    public RenovationDto execute() {
        return context.getService().find(context.getId());
    }
}
