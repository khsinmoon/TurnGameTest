package org.example.adapters.ui.card;

import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.DrawCardCMD;

public final class CardController {
    public CardController(CardView view, CommandBus bus) {
        view.onDrawClicked(() -> bus.dispatch(new DrawCardCMD()));
    }
}
