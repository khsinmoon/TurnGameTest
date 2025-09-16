package org.example.adapters.ui.timer;

public interface TimerPresenter {
    TimerViewModel present(int remainingSec, boolean running);
}