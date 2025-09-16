package org.example.adapters.ui.timer;


import org.example.domain.events.EventBus;
import org.example.domain.events.TimerTickedEvent;

import javax.swing.*;

public final class TimerService {
    private final EventBus bus;
    private final Timer swingTimer;
    private int remaining;
    private boolean running;

    public TimerService(EventBus bus) {
        this.bus = bus;
        this.swingTimer = new Timer(1000, e -> tick()); // 1s
        this.swingTimer.setRepeats(true);
    }

    public void start(int durationSec) {
        this.remaining = Math.max(0, durationSec);
        this.running = true;
        swingTimer.start();
        publish();
    }

    public void pause() {
        if (!running) {
            return;
        }
        running = false;
        swingTimer.stop();
        publish();
    }

    public void resume() {
        if (running || remaining <= 0) {
            return;
        }
        running = true;
        swingTimer.start();
        publish();
    }

    public void reset() {
        running = false;
        swingTimer.stop();
        remaining = 0;
        publish();
    }

    private void tick() {
        if (!running) {
            return;
        }
        if (remaining > 0) {
            remaining--;
            publish();
        }
        if (remaining <= 0) {
            running = false;
            swingTimer.stop();
            publish();
        }
    }

    private void publish() {
        bus.publish(new TimerTickedEvent(remaining, running));
    }
}