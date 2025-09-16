package org.example.adapters.ui.core;

import org.example.adapters.ui.Join.JoinPresenter;
import org.example.adapters.ui.board.BoardPresenter;
import org.example.adapters.ui.board.BoardView;
import org.example.adapters.ui.card.CardPresenter;
import org.example.adapters.ui.card.CardView;
import org.example.adapters.ui.dice.DicePresenter;
import org.example.adapters.ui.dice.DiceView;
import org.example.adapters.ui.score.ScorePresenter;
import org.example.adapters.ui.score.ScoreView;
import org.example.adapters.ui.timer.TimerPresenter;
import org.example.adapters.ui.timer.TimerView;
import org.example.domain.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.function.Supplier;

public class UiUpdater {
    private static final Logger log = LoggerFactory.getLogger(UiUpdater.class);
    private final EventBus eventBus;
    //state.get 호출 시 commandBus의 currentState() 호출
    private final Supplier<GameState> state;

    // 등록 가능한 뷰/프리젠터
    private DiceView diceView;
    private DicePresenter dicePresenter;
    private TimerView timerView;
    private TimerPresenter timerPresenter;
    private CardView cardView;
    private CardPresenter cardPresenter;
    private BoardView boardView;
    private BoardPresenter boardPresenter;
    private ScoreView scoreView;
    private ScorePresenter scorePresenter;
    private JoinPresenter joinPresenter;

    // 생성자
    public UiUpdater(EventBus eventBus, Supplier<GameState> state) {
        this.eventBus = eventBus;
        this.state = state;
        subscribeAll();
    }

    // 등록 API
    public UiUpdater withDice(DiceView v, DicePresenter p) {
        this.diceView = v;
        this.dicePresenter = p;
        return this;
    }

    public UiUpdater withTimer(TimerView v, TimerPresenter p) {
        this.timerView = v;
        this.timerPresenter = p;
        return this;
    }

    public UiUpdater withCard(CardView v, CardPresenter p) {
        this.cardView = v;
        this.cardPresenter = p;
        return this;
    }

    public UiUpdater withBoard(BoardView v, BoardPresenter p) {
        this.boardView = v;
        this.boardPresenter = p;
        return this;
    }

    public UiUpdater withScore(ScoreView v, ScorePresenter p) {
        this.scoreView = v;
        this.scorePresenter = p;
        return this;
    }

    public UiUpdater withJoin(JoinPresenter p) {
        this.joinPresenter = p;
        return this;
    }

    public void initialRender() {
        if (diceView != null && dicePresenter != null) {
            diceView.render(dicePresenter.present(state.get()));
        }
        if (timerView != null && timerPresenter != null) {
            timerView.render(timerPresenter.present(0, false)); // 초기표시
        }
        if (cardView != null && cardPresenter != null) {
            cardView.render(cardPresenter.present(state.get()));
        }
        if (boardView != null && boardPresenter != null) {
            boardView.render(boardPresenter.present(state.get()));
        }
        if (scoreView != null && scorePresenter != null && joinPresenter != null) {
            scoreView.render(scorePresenter.present(state.get()));
        }
    }

    private void subscribeAll() {
        /**
         * 이벤트 구독 (+ViewModel 렌더)
         * */
        // 플레이어 참여
        eventBus.subscribe(PlayerJoinedEvent.class, e -> {
            if (scoreView != null && joinPresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(joinPresenter.present(state.get())));
            }
        });

        eventBus.subscribe(SnapshotAppliedEvent.class, e -> {
            if (diceView != null && dicePresenter != null) {
                SwingUtilities.invokeLater(() -> diceView.render(dicePresenter.present(state.get())));
            }
            if (cardView != null && cardPresenter != null) {
                SwingUtilities.invokeLater(() -> cardView.render(cardPresenter.present(state.get())));
            }
            if (boardView != null && boardPresenter != null) {
                SwingUtilities.invokeLater(() -> boardView.render(boardPresenter.present(state.get())));
            }
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        }); //롤백


        // Dice 변화 → DiceView 갱신
        eventBus.subscribe(DiceRolledEvent.class, e -> {
            if (diceView != null && dicePresenter != null) {
                SwingUtilities.invokeLater(() -> diceView.render(dicePresenter.present(state.get())));
            }
        });
        eventBus.subscribe(TurnEndedEvent.class, e -> {
            if (diceView != null && dicePresenter != null) {
                SwingUtilities.invokeLater(() -> diceView.render(dicePresenter.present(state.get())));
            }
        });

        // Timer tick → TimerView 갱신
        eventBus.subscribe(TimerTickedEvent.class, e -> {
            if (timerView != null && timerPresenter != null) {
                SwingUtilities.invokeLater(() -> timerView.render(timerPresenter.present(e.remainingSec(), e.running())));
            }
        });

        // Card draw → CardView 갱신
        eventBus.subscribe(CardDrawnEvent.class, e -> {
            if (cardView != null && cardPresenter != null) {
                SwingUtilities.invokeLater(() -> cardView.render(cardPresenter.present(state.get())));
            }
        });

        // Piece moved → BoardView 갱신
        eventBus.subscribe(PieceMovedEvent.class, e -> {
            if (boardView != null && boardPresenter != null) {
                SwingUtilities.invokeLater(() -> boardView.render(boardPresenter.present(state.get())));
            }
        });

        // 히스토리
        eventBus.subscribe(UndoneEvent.class, e -> {
            if (diceView != null && dicePresenter != null) {
                SwingUtilities.invokeLater(() -> diceView.render(dicePresenter.present(state.get())));
            }
            if (cardView != null && cardPresenter != null) {
                SwingUtilities.invokeLater(() -> cardView.render(cardPresenter.present(state.get())));
            }
            if (boardView != null && boardPresenter != null) {
                SwingUtilities.invokeLater(() -> boardView.render(boardPresenter.present(state.get())));
            }
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        }); //롤백
        eventBus.subscribe(RedoneEvent.class, e -> {
            if (diceView != null && dicePresenter != null) {
                SwingUtilities.invokeLater(() -> diceView.render(dicePresenter.present(state.get())));
            }
            if (cardView != null && cardPresenter != null) {
                SwingUtilities.invokeLater(() -> cardView.render(cardPresenter.present(state.get())));
            }
            if (boardView != null && boardPresenter != null) {
                SwingUtilities.invokeLater(() -> boardView.render(boardPresenter.present(state.get())));
            }
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        }); //재적용

        // 점수 변경 → 관련 뷰 갱신(간단히 CardView만 다시 렌더; 점수 전용 패널이 있으면 거기도 렌더)
        eventBus.subscribe(ScoreChangedEvent.class, e -> {
            if (cardView != null && cardPresenter != null) {
                SwingUtilities.invokeLater(() ->
                        cardView.render(cardPresenter.present(state.get())));
            }
            // 보드/주사위 등 다른 뷰가 점수에 의존한다면 여기에 추가 렌더 호출
        });

        // 게임 종료 → 승자 알림(간단 팝업). 필요하면 전용 GameOverPanel로 교체 가능
        eventBus.subscribe(GameOverEvent.class, e -> {
            SwingUtilities.invokeLater(() -> {
                // 1) 팝업
                javax.swing.JOptionPane.showMessageDialog(
                        null,
                        "Winner: " + e.winner(),
                        "Game Over",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE
                );
                // 2) (선택) 입력 잠그기: 카드 드로우/주사위 굴리기 등 비활성화는 각 Presenter에서
                //   state.get().phase() == GAME_OVER 인지 보고 버튼 disabled 처리하도록 설계해두면 깔끔
            });
        });

        // GameStarted → 점수 초기화 표시
        eventBus.subscribe(GameStartedEvent.class, e -> {
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        });

        // ScoreChanged → 점수 갱신
        eventBus.subscribe(ScoreChangedEvent.class, e -> {
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        });

        // TurnEnded → 턴 표기 갱신
        eventBus.subscribe(TurnEndedEvent.class, e -> {
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        });

        // GameOver → 최종 표기 갱신
        eventBus.subscribe(GameOverEvent.class, e -> {
            if (scoreView != null && scorePresenter != null) {
                SwingUtilities.invokeLater(() -> scoreView.render(scorePresenter.present(state.get())));
            }
        });
    }
}
