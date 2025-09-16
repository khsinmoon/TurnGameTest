package org.example.usecase.handlers;

import org.example.domain.events.GameState;
import org.example.usecase.commands.Command;
import org.example.usecase.commands.CommandResult;

public interface CommandHandler<C extends Command> {
    CommandResult handle(GameState state, C command);

    Class<C> commandType();
}
