package org.example.adapters.ui.score;

import org.example.domain.events.GameState;
import org.example.domain.model.PlayerState;
import org.example.domain.model.Players;

import java.util.List;
import java.util.stream.Collectors;

public final class DefaultScorePresenter implements ScorePresenter {
    @Override
    public ScoreViewModel present(GameState s) {
        if (s.players() == null) {
            return new ScoreViewModel("참여자가 없습니다");
        }

        Players ps = s.players();
        List<PlayerState> all = ps.all();

        String result = all.stream()
                .map(p -> p.id() + ": " + p.name())
                .collect(Collectors.joining(", "));

        String turn = switch (s.phase()) {
            case IN_TURN -> " (Turn: " + ps.current().id() + ")";
            case GAME_OVER -> " (GAME OVER)";
            default -> "";
        };

        return new ScoreViewModel(result + turn);
    }
}
