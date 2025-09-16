package org.example.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.adapters.infra.NetEventBus;
import org.example.adapters.infra.SimpleCommandBus;
import org.example.adapters.ui.timer.TimerService;
import org.example.domain.events.*;
import org.example.usecase.handlers.*;
import org.example.usecase.commands.Command;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 좋아요—지금 구조를 거의 그대로 유지하면서 2대 컴퓨터에서 함께 진행할 수 있게 만드는 가장 얇은 길을 제안할게요. 핵심은:
 * - 서버 권위(Authoritative Server): 모든 명령은 서버에서만 처리 → 충돌/치트/동기화 문제 최소화
 * - 클라이언트는 얇게: UI 입력 → “원격 Command” 전송, 서버가 처리 후 이벤트/스냅샷을 브로드캐스트
 * - 기존 cmdBus/EventBus/UiUpdater를 네트워크 전송 계층으로 감싸는 데코레이터만 추가
 */
/**
 * 실서비스용으론 Netty/Jetty(WebSocket) 권장
 * 최소 예제로는 위와 같은 TCP+JSON 라인프레임으로 충분
 *
 */

/**
 * 서버 프로세스는 기존 단일 실행과 거의 동일
 * 네트워크 수신 → 버스 디스패치 → 이벤트 브로드캐스트가 추가
 *
 */
public final class ServerApp {
    private static final Logger log = LoggerFactory.getLogger(ServerApp.class);
    private final SimpleCommandBus cmdBus;
    private final NetEventBus eventBus;
    private final List<ClientConnection> clients = new CopyOnWriteArrayList<>();
    private final ObjectMapper om = new ObjectMapper();

    public ServerApp() {
        eventBus = new NetEventBus();
        cmdBus = new SimpleCommandBus(GameState.initial(), eventBus);
        // 핸들러 등록 (지금까지의 모든 것)
        // eventBus 구독하여 서버에서 온 이벤트를 네트워크로 브로드캐스트

        /**
         * SimpleEventBus 커멘드 등록: 커멘드와 핸들러 등록
         * */
        TimerService timerService = new TimerService(eventBus);
        cmdBus.register(new StartTimerHandler(timerService));
        cmdBus.register(new PauseTimerHandler(timerService));
        cmdBus.register(new ResumeTimerHandler(timerService));
        cmdBus.register(new ResetTimerHandler(timerService));

        cmdBus.register(new JoinGameHandler());
        cmdBus.register(new StartGameHandler());
        cmdBus.register(new RollDiceHandler());
        cmdBus.register(new EndTurnHandler());
        cmdBus.register(new DrawCardHandler());
        cmdBus.register(new MovePieceHandler());
        cmdBus.register(new UndoHandler(cmdBus));
        cmdBus.register(new RedoHandler(cmdBus));
        // 모든 DomainEvent는 broadcaseEvent 실행
        eventBus.subscribe(DomainEvent.class, ev -> {
            broadcastEvent(ev);
            if (ev instanceof PlayerJoinedEvent ||
                    ev instanceof UndoneEvent ||
                    ev instanceof RedoneEvent ||
                    ev instanceof PieceMovedEvent ||
                    ev instanceof TurnEndedEvent ||
                    ev instanceof CardDrawnEvent) {
                // 특정 이벤트 발생시 게임 상태 스냅샷 전송
                broadcastSnapshot();
            }
        });
    }

    public void startTcpConnect(int port) throws IOException {
        var server = new ServerSocket(port);
        new Thread(() -> {
            while (true) {
                Socket socket = null;
                try {
                    socket = server.accept();
                    var conn = new ClientConnection(socket);
                    clients.add(conn);
                    conn.start();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }, "accept-loop").start();
    }

    private void broadcastEvent(DomainEvent ev) {
        var eventMsg = new Wire.EventMsg(ev.getClass().getName(), toJson(ev));
        var event = new Wire.Envelope("event", null, null, toJson(eventMsg));
        clients.forEach(c -> c.send(event));
    }

    private void broadcastSnapshot() {
        try {
            var snap = new Wire.SnapshotMsg(om.writeValueAsString(cmdBus.currentState()));
            var event = new Wire.Envelope("snapshot", null, null, om.writeValueAsString(snap));
            clients.forEach(c -> c.send(event));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 객체 → Json
    private String toJson(Object o) {
        try {
            return om.writeValueAsString(o);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private final class ClientConnection {
        private final Socket s;
        private final PrintWriter out;
        private final BufferedReader in;
        private int playerId;

        ClientConnection(Socket s) throws IOException {
            this.s = s;
            this.out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
            this.in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
        }

        void start() {
            new Thread(this::readLoop, "client-" + s.getRemoteSocketAddress()).start();
            // 최초 Welcome 흐름
            this.playerId = assignPlayerId();
            send(new Wire.Envelope("welcome", null, null, toJson(new Wire.Welcome(playerId))));
            // 처음 접속한 클라이언트에게 전체 스냅샷 전송
            sendSnapshot();
        }

        void readLoop() {
            String line;
            try {
                while ((line = in.readLine()) != null) {
                    log.info("========================================================================================================================" +
                            "\nreadLoop() receiveMessage = {}", line);
                    Wire.Envelope env = om.readValue(line, Wire.Envelope.class);
                    if ("command".equals(env.type())) {
                        Wire.CommandMsg cmdMsg = om.readValue(env.bodyJson(), Wire.CommandMsg.class);

                        // 권한/턴 검증
                        if (!Objects.equals(cmdMsg.playerId(), playerId)) {
                            sendError("bad playerId");
                            continue;
                        }

                        if (!isLegalTurn(cmdMsg)) {
                            sendError("not your turn");
                            continue;
                        }

                        // 커맨드 역직렬화 → dispatch
                        Command cmd = deserializeCommand(cmdMsg.commandType(), cmdMsg.commandJson());
                        log.info("cmd = " + cmd);
                        cmdBus.dispatch(cmd);
                        // (이벤트 브로드캐스트는 eventBus 구독에서 이미 수행)
                        // (선택) 중요 체크포인트에 스냅샷 브로드캐스트
//                         broadcastSnapshotIfNeeded();
                    }
                }
            } catch (Exception ex) {
                log.info("네트워크 예외발생={}" + ex);
            } finally {
                // 연결 종료 처리
                log.info("네트워크 연결종료");
                clients.remove(this);
                try {
                    s.close();
                } catch (IOException ignore) {
                }
            }
        }

        private boolean isLegalTurn(Wire.CommandMsg m) {
            GameState gameState = cmdBus.currentState();
            // 예: 플레이어 구분이 필요한 명령만 체크
            return gameState.players() == null
                    || gameState.players().current().id() == m.playerId();
        }

        private Command deserializeCommand(String type, String json) {
            try {
                Class<?> cls = Class.forName(type);
                return (Command) om.readValue(json, cls);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void sendSnapshot() {
            Wire.SnapshotMsg snapshotMsg = new Wire.SnapshotMsg(toJson(cmdBus.currentState()));
            send(new Wire.Envelope("snapshot", null, null, toJson(snapshotMsg)));
        }

        void sendError(String msg) {
            send(new Wire.Envelope("error", null, null, toJson(new Wire.ErrorMsg(msg))));
        }

        void send(Wire.Envelope env) {
            String sendMessage = toJson(env);
            log.info("sendMessage = " + sendMessage);
            out.println(sendMessage);
        }
    }

    // todo 리팩토링하기
    private int assignPlayerId() {
        // 아주 단순: 연결 순서로 "P1","P2" 할당 (더 필요하면 Lobby/Matchmaker 설계)
//        return (clients.size() == 0) ? "P1" : "P2";
        return 0;
    }
}
