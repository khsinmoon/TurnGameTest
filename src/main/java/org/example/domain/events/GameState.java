// ─────────────────────────────────────────────────────────────────────────────
// Project: swing-boardgame-mvp-min
// Purpose: 아주 작은 MVP(+Controller) 구조의 동작 예제. 주사위 패널만 포함.
// How to run (Gradle 기준):
//   1) build.gradle.kts, settings.gradle.kts를 프로젝트 루트에 저장
//   2) src/main/java 하위에 각 파일 저장
//   3) ./gradlew run (Windows: gradlew.bat run)
// ─────────────────────────────────────────────────────────────────────────────

// ======= settings.gradle.kts =======


// ======= src/main/java/com/example/boardgame/org.example.domain/model/GameState.java =======
package org.example.domain.events;

import org.example.domain.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public record GameState(
        boolean canRoll, // 현재 굴릴 수 있는지(턴, 상태 등 단순화)
        int[] getDiceValues,
        Deck deck,
        Card drawnCard,
        Board board,
        Players players,
        GamePhase phase,
        int targetScore,
        int winner
) {
    // compact constructor: 방어적 복사 + 기본값 정리
    public GameState {
        if (getDiceValues != null) {
            getDiceValues = Arrays.copyOf(getDiceValues, getDiceValues.length);
        }
        if (phase == null) {
            phase = GamePhase.NOT_STARTED;
        }
        log.info("GameState 생성 완료");
    }

    private static final Logger log = LoggerFactory.getLogger(GameState.class);

    public GameState() {
        this(false, null, null, null, null, null, GamePhase.NOT_STARTED, 0, -1);
    }

    public static GameState initial() {
        return new GameState();
    }

    // ---- with 메서드들 (불변 갱신) ----
    public GameState withDice(int d1, int d2) {
        log.info("[withDeckAndDraw()] 주사위 변경 d1:{}, d2:{}", d1, d2);
        // 굴리면 이번 턴에는 더 못 굴린다고 가정 → canRoll=false
        return new GameState(false, new int[]{d1, d2}, deck, drawnCard, board, players, phase, targetScore, winner);
    }

    public GameState withDeckAndDraw(Card drawn, Deck newDeck) {
        log.info("[withDeckAndDraw()] Card: {}, Deck: {}", drawn, newDeck);
        return new GameState(canRoll, getDiceValues, newDeck, drawn, board, players, phase, targetScore, winner);
    }

    public GameState withBoard(Board newBoard) {
        log.info("[withBoard()] Board: {}", newBoard);
        return new GameState(canRoll, getDiceValues, deck, drawnCard, newBoard, players, phase, targetScore, winner);
    }

    public GameState withPlayers(Players p) {
        log.info("[withPlayers()] Players: {}", p);
        return new GameState(canRoll, getDiceValues, deck, drawnCard, board, p, phase, targetScore, winner);
    }

    public GameState withPhase(GamePhase ph) {
        log.info("[withPhase()] GamePhase: {}", ph);
        return new GameState(canRoll, getDiceValues, deck, drawnCard, board, players, ph, targetScore, winner);
    }

    public GameState withTargetScore(int ts) {
        log.info("[withTargetScore()] TargetScore: {}", ts);
        return new GameState(canRoll, getDiceValues, deck, drawnCard, board, players, phase, ts, winner);
    }

    public GameState withWinner(int id) {
        log.info("[withWinner()] Winner: {}", id);
        return new GameState(canRoll, getDiceValues, deck, drawnCard, board, players, phase, targetScore, id);
    }

    public GameState withCanRoll(boolean canRoll) {
        log.info("[withCanRoll()] canRoll: {}", canRoll);
        return new GameState(canRoll, getDiceValues, deck, drawnCard, board, players, phase, targetScore, winner);
    }
}



