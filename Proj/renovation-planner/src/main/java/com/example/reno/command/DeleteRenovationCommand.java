package com.example.reno.command;

public class DeleteRenovationCommand implements Command<Void> {
    private final CommandContext context;

    public DeleteRenovationCommand(CommandContext context) {
        this.context = context;
    }

    @Override
    public Void execute() {
        context.getService().deleteRenovation(context.getId());
        return null;
    }
}
