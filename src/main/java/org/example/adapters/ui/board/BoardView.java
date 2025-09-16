package org.example.adapters.ui.board;

public interface BoardView {
    void render(BoardViewModel vm);

    void onMoveUp(Runnable r);

    void onMoveDown(Runnable r);

    void onMoveLeft(Runnable r);

    void onMoveRight(Runnable r);
}