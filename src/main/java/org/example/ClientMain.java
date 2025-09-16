package org.example;

import org.example.adapters.infra.NetCommandBus;
import org.example.adapters.infra.SimpleEventBus;
import org.example.adapters.ui.Join.DefaultJoinPresenter;
import org.example.adapters.ui.board.BoardController;
import org.example.adapters.ui.board.BoardPanel;
import org.example.adapters.ui.board.BoardPresenter;
import org.example.adapters.ui.board.DefaultBoardPresenter;
import org.example.adapters.ui.card.CardController;
import org.example.adapters.ui.card.CardPanel;
import org.example.adapters.ui.card.CardPresenter;
import org.example.adapters.ui.card.DefaultCardPresenter;
import org.example.adapters.ui.core.UiUpdater;
import org.example.adapters.ui.dice.DefaultDicePresenter;
import org.example.adapters.ui.dice.DiceController;
import org.example.adapters.ui.dice.DicePanel;
import org.example.adapters.ui.dice.DicePresenter;
import org.example.adapters.ui.score.DefaultScorePresenter;
import org.example.adapters.ui.score.ScorePanel;
import org.example.adapters.ui.score.ScorePresenter;
import org.example.adapters.ui.timer.DefaultTimerPresenter;
import org.example.adapters.ui.timer.TimerController;
import org.example.adapters.ui.timer.TimerPanel;
import org.example.adapters.ui.timer.TimerPresenter;
import org.example.domain.events.EventBus;
import org.example.usecase.commands.JoinGameCMD;
import org.example.usecase.commands.RedoCMD;
import org.example.usecase.commands.StartGameCMD;
import org.example.usecase.commands.UndoCMD;

import javax.swing.*;
import java.awt.*;

public final class ClientMain {
    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 5555;
        SwingUtilities.invokeLater(() -> start(host, port));
    }

    private static void start(String host, int port) {
        try {
            /**
             * INFRA 생성: EventBus, CommandBus 생성
             * */
            // 로컬 이벤트버스 (UI가 구독)
            EventBus localBus = new SimpleEventBus();
            var cmdBus = new NetCommandBus(host, port, localBus); // 네트워크 버스

            /**
             * View 생성
             * */
            // 프레임 생성/설정
            JFrame f = new JFrame("Boardgame Multiple");
            f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
//            f.setLayout(new BorderLayout(8, 8));
            f.setLayout((new GridLayout(4, 1, 8, 8)));

            f.setSize(800, 800);
            f.setLocationRelativeTo(null);
            f.setVisible(true);

            // 레이아웃 생성/설정
            JPanel one = new JPanel(new GridLayout(1, 2, 8, 8));
            JPanel two = new JPanel(new GridLayout(1, 2, 8, 8));
            JPanel three = new JPanel(new GridLayout(1, 4, 8, 8));
            JPanel four = new JPanel(new GridLayout(1, 1, 8, 8));

            // 컴포넌트 생성/설정
            DicePanel dicePanel = new DicePanel();
            TimerPanel timerPanel = new TimerPanel();
            CardPanel cardPanel = new CardPanel();
            BoardPanel boardPanel = new BoardPanel();
            JButton joinPanel = new JButton("Join");

            // 되돌리기/복원하기 버튼
            JButton undoBtn = new JButton("Undo");
            JButton redoBtn = new JButton("Redo");

            // 시작 버튼
            JButton startBtn = new JButton("Start Game");
            ScorePanel scorePanel = new ScorePanel();

            /**
             * View 등록
             * */
            one.add(dicePanel);
            one.add(timerPanel);
            two.add(cardPanel);
            two.add(boardPanel);
            three.add(undoBtn);
            three.add(redoBtn);
            three.add(startBtn);
            three.add(joinPanel);
            four.add(scorePanel);

            f.add(one);
            f.add(two);
            f.add(three);
            f.add(four);

            /**
             * Controller 생성: 유저 입력 → 명령 변환 (입력 이벤트 핸들러)
             * */
            new DiceController(dicePanel, cmdBus, cmdBus::currentState);
            new TimerController(timerPanel, cmdBus);
            new CardController(cardPanel, cmdBus);
            new BoardController(boardPanel, cmdBus, cmdBus::currentState);
            undoBtn.addActionListener(e -> cmdBus.dispatch(new UndoCMD())); //롤백
            redoBtn.addActionListener(e -> cmdBus.dispatch(new RedoCMD())); //재적용
            startBtn.addActionListener(e -> cmdBus.dispatch(new StartGameCMD()));
            joinPanel.addActionListener(e -> cmdBus.dispatch(new JoinGameCMD("test")));


            /**
             * Presenter 생성: 도메인 상태 → 뷰모델 변환
             * */
            DicePresenter dicePresenter = new DefaultDicePresenter();
            TimerPresenter timerPresenter = new DefaultTimerPresenter();
            CardPresenter cardPresenter = new DefaultCardPresenter();
            BoardPresenter boardPresenter = new DefaultBoardPresenter();
            ScorePresenter scorePresenter = new DefaultScorePresenter();

            /**
             * EventBus 이벤트 등록: 이벤트와 핸들러 등록
             * */
            // UiUpdater 구성 (각 패널/프리젠터 등록)
            new UiUpdater(localBus, cmdBus::currentState)
                    .withDice(dicePanel, dicePresenter)
                    .withTimer(timerPanel, timerPresenter)
                    .withCard(cardPanel, cardPresenter)
                    .withBoard(boardPanel, boardPresenter)
                    .withScore(scorePanel, scorePresenter)
                    .withJoin(new DefaultJoinPresenter());

            // 초기 렌더는 서버 스냅샷 도착 후 SnapshotAppliedEvent가 트리거
            // 필요하면 ui.initialRender() 임시 호출 가능

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "네트워크 초기화 실패: " + e.getMessage());
        }
    }
}
