package org.example.adapters.ui.card;

import org.example.domain.events.GameState;
import org.example.domain.model.Card;

public final class DefaultCardPresenter implements CardPresenter {
    @Override
    public CardViewModel present(GameState s) {
        Card last = s.drawnCard();
        String label = (last == null) ? "(no card)" : last.toString();
        boolean canDraw = true; // 규칙 연동 시 변경

        return new CardViewModel(label, canDraw);
    }
}