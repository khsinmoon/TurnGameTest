package org.example.usecase.handlers;

import org.example.domain.events.*;
import org.example.domain.model.*;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.DrawCardCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.example.domain.model.GamePhase.GAME_OVER;

public final class DrawCardHandler implements CommandHandler<DrawCardCMD> {
    private static final Logger log = LoggerFactory.getLogger(DrawCardHandler.class);
    private final Random rng = new SecureRandom();

    @Override
    public CommandResult handle(GameState state, DrawCardCMD c) {
        log.info("[Handler] 실행");
        // NOTE: GameState가 deck/lastDrawnCard/board 필드를 포함하도록 업데이트
        Deck deck = state.deck();
        if (deck == null || deck.size() == 0) {
            deck = Deck.shuffled(rng);
        }

        // 이벤트 리스트
        List<DomainEvent> events = new ArrayList<>();

        // Deck에서 Card를 Draw
        Deck.DrawResult r = deck.draw(); // Deck에서 Card를 한장 뽑음
        GameState newState = state.withDeckAndDraw(r.card(), r.remaining()); // GameState 갱신
        events.add(new CardDrawnEvent(r.card())); // 카드 드로우 이벤트 추가

        // 점수 반영 (게임 시작 전이면 players가 null일 수 있음 → StartGameCMD 후에 사용 권장)
        if (r.card() != null && state.players() != null && state.phase() != GAME_OVER) {
            // 현재 플레이어 획득
            Players players = state.players();
            PlayerState currentPlayer = players.current();

            // 현재 플레이어 점수 갱신
            int delta = rankScore(r.card().rank());     // 랭크 → 점수
            Players updatedPlayers = players.withScore(currentPlayer.id(), delta);
            newState = newState.withPlayers(updatedPlayers);

            // 현재 플레이어 갱신된 점수 조회
            int newScore = updatedPlayers.current().score();
            events.add(new ScoreChangedEvent(currentPlayer.id(), newScore, delta)); // 점수 변경 이벤트 추가

            // 승리 판정: 목표 점수 도달 시
            if (newScore >= state.targetScore()) {
                System.out.println("newScore ========================= " + state.targetScore());
                newState = newState.withPhase(GAME_OVER).withWinner(currentPlayer.id());
                events.add(new GameOverEvent(currentPlayer.id())); // 게임 종료 이벤트 추가
            }
        }

        return new CommandResult(newState, events);
    }

    @Override
    public Class<DrawCardCMD> commandType() {
        return DrawCardCMD.class;
    }

    // 랭크 → 점수 매핑 (간단 규칙)
    private int rankScore(Card.Rank r) {
        return switch (r) {
            case A -> 1;
            case TWO -> 2;
            case THREE -> 3;
            case FOUR -> 4;
            case FIVE -> 5;
            case SIX -> 6;
            case SEVEN -> 7;
            case EIGHT -> 8;
            case NINE -> 9;
            case TEN, J, Q, K -> 10;
        };
    }
}