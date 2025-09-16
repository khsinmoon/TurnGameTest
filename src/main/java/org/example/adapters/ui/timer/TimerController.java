package org.example.adapters.ui.timer;


import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.PauseTimerCMD;
import org.example.usecase.commands.ResetTimerCMD;
import org.example.usecase.commands.ResumeTimerCMD;
import org.example.usecase.commands.StartTimerCMD;

public final class TimerController {
    public TimerController(TimerView view, CommandBus bus) {
        view.onStart(() -> bus.dispatch(new StartTimerCMD(10))); // 데모: 10초
        view.onPause(() -> bus.dispatch(new PauseTimerCMD()));
        view.onResume(() -> bus.dispatch(new ResumeTimerCMD()));
        view.onReset(() -> bus.dispatch(new ResetTimerCMD()));
    }
}