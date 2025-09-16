package org.example.adapters.ui.timer;

public interface TimerView {
    void render(TimerViewModel vm);
    void onStart(Runnable r);
    void onPause(Runnable r);
    void onResume(Runnable r);
    void onReset(Runnable r);
}