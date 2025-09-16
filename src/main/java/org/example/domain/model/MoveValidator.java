package org.example.domain.model;


public final class MoveValidator {
    public boolean isLegal(Board b, String pieceId, Position to) {
        var p = b.piece(pieceId);
        if (p == null) {
            return false;
        }

        // 보드 경계 체크
        if (to.x() < 0 || to.y() < 0 || to.x() >= b.width() || to.y() >= b.height()) {
            return false;
        }

        // 한 칸만(상하좌우) 이동
        int dx = Math.abs(to.x() - p.pos().x());
        int dy = Math.abs(to.y() - p.pos().y());

        return (dx + dy) == 1;
    }
}