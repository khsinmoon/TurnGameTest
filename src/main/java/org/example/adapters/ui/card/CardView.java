package org.example.adapters.ui.card;

public interface CardView {
    void render(CardViewModel vm);

    void onDrawClicked(Runnable action);
}