package org.example.adapters.ui.timer;

public final class DefaultTimerPresenter implements TimerPresenter {
    private static String fmt(int s) {
        int m = s / 60, r = s % 60;
        return String.format("%02d:%02d", m, r);
    }

    @Override
    public TimerViewModel present(int remainingSec, boolean running) {
        String label = fmt(remainingSec) + (running ? " ⏱" : " ⏸");
        return new TimerViewModel(label, running, remainingSec);
    }
}