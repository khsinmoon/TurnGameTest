package org.example.domain.model;

/**
 * 플레이어 1명에 대한 상태(점수 포함).
 *
 */
public record PlayerState(int id, String name, int score) {
    public PlayerState addScore(int delta) {
        return new PlayerState(id, name, Math.max(0, score + delta));
    }
}