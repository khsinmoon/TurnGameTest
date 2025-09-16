package org.example.domain.model;

/**
 * 게임의 흐름을 관리하는 단순 enum
 *
 */
public enum GamePhase {
    NOT_STARTED, // 게임 시작 전
    IN_TURN,     // 게임 시작 후
    GAME_OVER    // 게임 종료
}