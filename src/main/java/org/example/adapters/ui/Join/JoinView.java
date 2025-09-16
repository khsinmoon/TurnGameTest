package org.example.adapters.ui.Join;

public interface JoinView {
    void onJoinClicked();

    String getPlayerName();

    void onJoinClicked(Runnable r);
}
