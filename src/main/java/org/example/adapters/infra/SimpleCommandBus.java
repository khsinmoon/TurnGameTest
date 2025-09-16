package org.example.adapters.infra;

import org.example.domain.events.*;
import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.Command;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.RedoCMD;
import org.example.usecase.commands.UndoCMD;
import org.example.usecase.handlers.CommandHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * CommandBus: 명령(Command)를 받아 해당 핸들러를 찾아 실행, 현재 GameState를 교체
 * 1. publish(event)하면 해당 이벤트 타입을 subscribe 한 콜백이 호출 됨
 * 2. UI는 이걸 구독해 화면을 갱신함
 * ex. DiceRolled 수신 -> 주사위 패널 다시 그리기
 * dispatch 성공 시, 이전 상태를 undoStack에 push, redoStack은 clear
 * undo/redo 시에는 이벤트(Undone/Redone)를 발행하여 UI 갱신 트리거
 */
public final class SimpleCommandBus implements CommandBus, HistoryController {
    private static final Logger log = LoggerFactory.getLogger(SimpleCommandBus.class);
    private final Map<Class<?>, CommandHandler<?>> handlers = new HashMap<>();
    private final EventBus eventBus;
    private GameState state;

    // 히스토리 변수
    private final Deque<GameState> undoStack = new ArrayDeque<>();
    private final Deque<GameState> redoStack = new ArrayDeque<>();
    private final int maxHistory = 200; // 필요 시 조정

    public SimpleCommandBus(GameState initialState, EventBus eventBus) {
        this.state = initialState;
        this.eventBus = eventBus;
    }

    @Override
    public <C extends Command> void register(CommandHandler<C> handler) {
        handlers.put(handler.commandType(), handler);
    }

    @Override
    public GameState dispatch(Command command) {
        log.info("[dispatch()] {}", command);

        // 명령어를 통해 핸들러 획득
        @SuppressWarnings("unchecked")
        CommandHandler<Command> h = (CommandHandler<Command>) handlers.get(command.getClass());

        // 핸들러가 없음
        if (h == null) {
            // 커멘드가 없다는 예외 발생
            log.info("[dispatch()] 핸들러 없음: {}", command.getClass());
            return state;
        }

        // 이전 상태
        GameState prevState = state;

        // 핸들러 실행
        CommandResult result = h.handle(state, command);

        // 순서1: 현재 상태 획득
        GameState newState = result.newState();

        // 순서2: 게임 상태 저장
        boolean changed = newState != prevState; // 불변 가정: 참조 비교로 변경 여부 판단
        boolean record = shouldRecordHistory(command) && changed; // 기록 가능 여부 판단
        if (record) {
            log.info("게임 상태 저장 전: {}", undoStack);
            // 이전 상태 저장
            undoStack.push(prevState);
            // 이전 상태 삭제
            if (undoStack.size() > maxHistory) {
                undoStack.removeLast();
            }
            // 새로운 분기 시작: Redo 불가 초기화
            redoStack.clear();
            log.info("게임 상태 저장 후: {}", undoStack);
        }
        // 현재 상태 변경
        state = newState;

        // 순서3: 이벤트 발행
        for (DomainEvent ev : result.events()) {
            eventBus.publish(ev);
        }

        log.info("[dispatch()] 핸들러 종료: {}", command.getClass());
        return state;
    }

    @Override
    public GameState currentState() {
        log.info("[currentState()] {}", state);
        return state;
    }

    // ---------------- HistoryController ----------------
    private boolean shouldRecordHistory(Command cmd) {
        // UndoCMD, RedoCMD는 History 기록 생략
        return !(cmd instanceof UndoCMD || cmd instanceof RedoCMD);
    }

    @Override
    public synchronized boolean canUndo() {
        return !undoStack.isEmpty();
    }

    @Override
    public synchronized boolean canRedo() {
        return !redoStack.isEmpty();
    }

    @Override
    public synchronized GameState undo() {
        if (!canUndo()) {
            return state;
        }

        GameState prev = undoStack.pop();
        redoStack.push(state);
        state = prev;
        if (eventBus != null) {
            eventBus.publish(new UndoneEvent());
        }
        return state;
    }

    @Override
    public synchronized GameState redo() {
        if (!canRedo()) {
            return state;
        }
        GameState next = redoStack.pop();
        undoStack.push(state);
        state = next;
        if (eventBus != null) {
            eventBus.publish(new RedoneEvent());
        }
        return state;
    }
}
