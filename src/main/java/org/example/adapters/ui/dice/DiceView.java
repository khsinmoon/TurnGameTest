package org.example.adapters.ui.dice;

public interface DiceView {
    void render(DiceViewModel vm);

    void onRollClicked(Runnable action);

    void onEndTurnBtn(Runnable action);
}
