package org.example.domain.model;

import java.util.ArrayList;
import java.util.List;

public record Players(List<PlayerState> all, int currentIndex) {

    public Players add(PlayerState p) {
        var copy = new ArrayList<>(all);
        copy.add(p);
        return new Players(copy, currentIndex);
    }

    public PlayerState current() {
        return all.get(currentIndex);
    }

    // 점수 갱신
    public Players withScore(int id, int delta) {
        var copy = new ArrayList<>(all);
        for (int i = 0; i < copy.size(); i++) {
            if (copy.get(i).id() == id) {
                copy.set(i, copy.get(i).addScore(delta));
            }
        }
        return new Players(copy, currentIndex);
    }

    // 턴 넘기기
    public Players nextTurn() {
        return new Players(all, (currentIndex + 1) % all.size());
    }

    // 두 명 기본 시작
    public static Players two() {
        return new Players(
                List.of(
                        new PlayerState(0, "첫번째", 0),
                        new PlayerState(1, "두번째", 0)
                ),
                0
        );
    }
}
