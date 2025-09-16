package org.example.usecase.handlers;

import org.example.domain.events.GameState;
import org.example.domain.events.PieceMovedEvent;
import org.example.domain.model.Board;
import org.example.domain.model.Piece;
import org.example.domain.rules.MoveValidator;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.MovePieceCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.example.usecase.commands.CommandResult.noChange;

public final class MovePieceHandler implements CommandHandler<MovePieceCMD> {
    private static final Logger log = LoggerFactory.getLogger(MovePieceHandler.class);
    private final MoveValidator validator = new MoveValidator();

    @Override
    public CommandResult handle(GameState s, MovePieceCMD c) {
        log.info("[Handler] 실행");

        Board board = s.board();
        if (board == null) {
            log.info("board == null");
            board = Board.withSinglePiece(5, 5, "P1", 2, 2);
        }
        assert board != null : "Board 생성 실패";

        Piece piece = board.piece(c.pieceId());
        if (piece == null) {
            log.info("piece == null, {}", board);
            return noChange(s.withBoard(board));
        }
        log.info("{}", piece);

        if (!validator.isLegal(board, c.pieceId(), c.to())) {
            log.info("validator.isLegal가 false");
            return noChange(s.withBoard(board));
        }

        Board next = board.move(c.pieceId(), c.to());
        GameState gameState = s.withBoard(next);
        return new CommandResult(gameState, List.of(new PieceMovedEvent(c.pieceId(), piece.pos(), c.to())));
    }

    @Override
    public Class<MovePieceCMD> commandType() {
        return MovePieceCMD.class;
    }
}