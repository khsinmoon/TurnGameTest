package org.example.adapters.ui.Join;

import org.example.domain.events.GameState;

public final class DefaultJoinPresenter implements JoinPresenter {
    @Override
    public JoinViewModel present(GameState s) {
        return new JoinViewModel(s.toString());
    }
}
