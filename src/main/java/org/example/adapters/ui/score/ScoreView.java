package org.example.adapters.ui.score;

import org.example.adapters.ui.Join.JoinViewModel;

public interface ScoreView {
    void render(ScoreViewModel vm);

    void render(JoinViewModel vm);
}