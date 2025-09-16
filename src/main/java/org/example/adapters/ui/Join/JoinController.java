package org.example.adapters.ui.Join;

import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.JoinGameCMD;

public final class JoinController {
    public JoinController(JoinView view, CommandBus bus) {
        view.onJoinClicked(() -> {
            String name = view.getPlayerName().trim();
            if (name.isEmpty()) {
                return;
            }

            bus.dispatch(new JoinGameCMD(name));
        });
    }
}