package org.example.usecase.bus;

import org.example.domain.events.GameState;
import org.example.usecase.commands.Command;
import org.example.usecase.handlers.CommandHandler;

public interface CommandBus {
    <C extends Command> void register(CommandHandler<C> handler);

    GameState dispatch(Command command);

    GameState currentState();
}
