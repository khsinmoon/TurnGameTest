package org.example;

import org.example.adapters.infra.SimpleCommandBus;
import org.example.adapters.infra.SimpleEventBus;
import org.example.adapters.ui.Join.DefaultJoinPresenter;
import org.example.adapters.ui.board.BoardController;
import org.example.adapters.ui.board.BoardPanel;
import org.example.adapters.ui.board.DefaultBoardPresenter;
import org.example.adapters.ui.card.CardController;
import org.example.adapters.ui.card.CardPanel;
import org.example.adapters.ui.card.DefaultCardPresenter;
import org.example.adapters.ui.core.UiUpdater;
import org.example.adapters.ui.dice.DefaultDicePresenter;
import org.example.adapters.ui.dice.DiceController;
import org.example.adapters.ui.dice.DicePanel;
import org.example.adapters.ui.score.DefaultScorePresenter;
import org.example.adapters.ui.score.ScorePanel;
import org.example.adapters.ui.timer.DefaultTimerPresenter;
import org.example.adapters.ui.timer.TimerController;
import org.example.adapters.ui.timer.TimerPanel;
import org.example.adapters.ui.timer.TimerService;
import org.example.domain.events.EventBus;
import org.example.domain.events.GameState;
import org.example.usecase.commands.RedoCMD;
import org.example.usecase.commands.StartGameCMD;
import org.example.usecase.commands.UndoCMD;
import org.example.usecase.handlers.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

public final class SingleMain {
    private static final Logger log = LoggerFactory.getLogger(SingleMain.class);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SingleMain::start);
    }

    private static void start() {
        /**
         * INFRA 생성: EventBus, CommandBus 생성
         * */
        GameState initState = GameState.initial(); // 모델 초기 설정
        EventBus localBus = new SimpleEventBus();
        SimpleCommandBus cmdBus = new SimpleCommandBus(initState, localBus);

        /**
         * View 생성
         * */
        // 프레임 생성/설정
        JFrame f = new JFrame("Boardgame Single");
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(8, 8));
        f.setSize(800, 400);
        f.setLocationRelativeTo(null);
        f.setVisible(true);

        // 레이아웃 생성/설정
        JPanel topRow = new JPanel(new GridLayout(1, 2, 8, 8));
        JPanel midRow = new JPanel(new GridLayout(1, 2, 8, 8));
        JPanel btmRow = new JPanel(new GridLayout(1, 4, 8, 8));

        // 컴포넌트 생성/설정
        DicePanel dicePanel = new DicePanel();
        TimerPanel timerPanel = new TimerPanel();
        CardPanel cardPanel = new CardPanel();
        BoardPanel boardPanel = new BoardPanel();

        // 되돌리기/복원하기 버튼
        JButton undoBtn = new JButton("Undo");
        JButton redoBtn = new JButton("Redo");

        // 시작 버튼
        JButton startBtn = new JButton("Start Game");
        ScorePanel scorePanel = new ScorePanel();

        /**
         * View 등록
         * */
        topRow.add(dicePanel);
        topRow.add(timerPanel);
        midRow.add(cardPanel);
        midRow.add(boardPanel);
        btmRow.add(undoBtn);
        btmRow.add(redoBtn);
        btmRow.add(startBtn);
        btmRow.add(scorePanel);

        f.add(topRow, BorderLayout.NORTH);
        f.add(midRow, BorderLayout.CENTER);
        f.add(btmRow, BorderLayout.SOUTH);


        /**
         * Controller 생성: 유저 입력 → 명령 변환 (클라이언트)
         * */
        new DiceController(dicePanel, cmdBus, cmdBus::currentState);
        new TimerController(timerPanel, cmdBus);
        new CardController(cardPanel, cmdBus);
        new BoardController(boardPanel, cmdBus, cmdBus::currentState);
        undoBtn.addActionListener(e -> cmdBus.dispatch(new UndoCMD())); //롤백
        redoBtn.addActionListener(e -> cmdBus.dispatch(new RedoCMD())); //재적용
        startBtn.addActionListener(e -> cmdBus.dispatch(new StartGameCMD()));

        /**
         * CommandBus 커멘드 등록: 커멘드와 핸들러 등록 (클라/서버)
         * */
        TimerService timerService = new TimerService(localBus);
        cmdBus.register(new StartTimerHandler(timerService));
        cmdBus.register(new PauseTimerHandler(timerService));
        cmdBus.register(new ResumeTimerHandler(timerService));
        cmdBus.register(new ResetTimerHandler(timerService));

        cmdBus.register(new StartGameHandler());
        cmdBus.register(new RollDiceHandler());
        cmdBus.register(new EndTurnHandler());
        cmdBus.register(new DrawCardHandler());
        cmdBus.register(new MovePieceHandler());

        cmdBus.register(new UndoHandler(cmdBus));
        cmdBus.register(new RedoHandler(cmdBus));

        /**
         * EventBus 이벤트 등록: 이벤트와 핸들러 등록
         * */
        /**
         * Presenter 생성: 도메인 상태 → 뷰모델 변환 (서버)
         * */
        // UiUpdater 구성 (각 패널/프리젠터 등록)
        UiUpdater ui = new UiUpdater(localBus, cmdBus::currentState)
                .withDice(dicePanel, new DefaultDicePresenter())
                .withTimer(timerPanel, new DefaultTimerPresenter())
                .withCard(cardPanel, new DefaultCardPresenter())
                .withBoard(boardPanel, new DefaultBoardPresenter())
                .withScore(scorePanel, new DefaultScorePresenter())
                .withJoin(new DefaultJoinPresenter());

        // 초기 랜더링 한번에 진행
        ui.initialRender();
    }

    private static void createView() {
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// [확장 가이드] (요약)
// 1) "EndTurn" 유스케이스 추가 -> 핸들러에서 state.enableRoll() 반환.
// 2) CardPanel / BoardPanel / TimerPanel도 동일 패턴( View, Presenter, Controller, ViewModel )으로 구성.
// 3) 공용 UiUpdater를 두고, 특정 DomainEvent 수신 시 각 Presenter를 호출해 각 View에 render.
// 4) Undo/Redo: SimpleCommandBus에 상태 스택 두고, dispatch 성공 시 push.
// 5) Save/Load: GameState용 DTO와 Json 어댑터 추가(도메인은 순수 객체 유지).
// ─────────────────────────────────────────────────────────────────────────────
// [아키텍쳐] 여러 패턴이 조합된 Clean/Hexagonal 계열 아키텍쳐
// 1_UI층_MVP 패턴              : View - Presenter - ViewModel
// 2_App층_CQRS의 Command 사이드 : Controller -> CommandBus -> CommandHandler
// 3_Domain층_DDD 도메인 이벤트   : GameState(불변/스냅샷) + Domain Events
// 4_통신/연결부_이벤트 드리븐     : EventBus(pub/sub)를 통해 커밋 후 이벤트 발행, 구독자(보통 Presenter)가 이를 받아 UI 갱신
// 5_경계/의존성_Clean Architecture / Hexagonal(Ports & Adapters) 철학에 부합
// ─────────────────────────────────────────────────────────────────────────────
// [역할]
// View            : 화면을 그림
// Controller      : 유저 입력 → 명령 변환
// Command         : 동기 호출, 일대일  (일어난 사실, 과거 시제 이름)
// Command Handler : 명령 처리와 게임 상태 갱신
// Event           : 비동기 호출, 일대다 (일어난 사실, 동사/명령 이름)
// Event Handler   : 이벤트 처리 화면 갱신
// Presenter       : 도메인 상태 → 뷰모델 변환
// GameState       : 도메인 규칙과 상태 보관
// ─────────────────────────────────────────────────────────────────────────────
// [동작 순서]
// (클라) 순서1_사용자 입력       : View가 User Event 수신
// (클라) 순서2_Controller      : User Event를 Command로 변환하여 CommandBus에 전달 (입력 이벤트 핸들러)
// (클라) 순서3_CommandBus      : Command의 Handler를 획득 후 호출
// (클라) 순서4_Command Handler : Handler는 Server에 Command 전송
// (서버) 순서5_CommandBus      : Command를 Handler로 변환
// (서버) 순서6_Command Handler : Handler 실행 → CommandResult(newState, events) 반환
// (서버) 순서7_CommandBus      : currentState = newState 로 커밋 → events를 EventBus에 발행
// (서버) 순서6_EventBus        : Event의 Handler를 획득 후 호출
// (서버) 순서7_Event Handler   : Handler 실행
// (서버) 순서7_Presenter       : (이벤트 구독자에서) commandBus.currentState()를 ViewModel로 변환
// (서버) 순서8_View            : ViewModel을 이용해 UI 반영
// ─────────────────────────────────────────────────────────────────────────────
