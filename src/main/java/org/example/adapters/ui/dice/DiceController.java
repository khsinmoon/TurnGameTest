package org.example.adapters.ui.dice;

import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.EndTurnCMD;
import org.example.usecase.commands.RollDiceCMD;

import java.util.function.Supplier;

public final class DiceController {
    // UI 이벤트 -> 도메인 명령으로 변환
    public DiceController(DiceView view, CommandBus bus, Supplier<?> stateSupplier) {
        // 뷰의 클릭 이벤트 -> CommandBus에 RollDice 명령어를 전송
        view.onRollClicked(() -> bus.dispatch(new RollDiceCMD()));

        // End Turn에 대한 컨트롤러
        view.onEndTurnBtn(() -> bus.dispatch(new EndTurnCMD()));
    }
}
