package org.example.adapters.infra;

import org.example.domain.events.GameState;

public interface HistoryController {
    boolean canUndo();
    boolean canRedo();
    GameState undo();
    GameState redo();
}