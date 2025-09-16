package org.example.domain.rules;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.domain.model.Board;
import org.example.domain.model.Piece;
import org.example.domain.model.Position;
import org.example.usecase.handlers.MovePieceHandler;

public final class MoveValidator {
    private static final Logger log = LoggerFactory.getLogger(MovePieceHandler.class);

    public boolean isLegal(Board b, String pieceId, Position to) {
        log.info("isLegal(): Board {}, String {}, Position {}", b, pieceId, to);
        Piece p = b.piece(pieceId);

        // 피스 유무 체크
        if (p == null) {
            return false;
        }

        // 보드 경계 체크
        if (to.x() < 0 || to.y() < 0 || to.x() >= b.width() || to.y() >= b.height()) {
            return false;
        }

        // 한칸 이동 체크  (상하좌우 한 칸만 이동 가능)
        int dx = Math.abs(to.x() - p.pos().x());
        int dy = Math.abs(to.y() - p.pos().y());
        return (dx + dy) == 1;
    }
}