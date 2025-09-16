package org.example.adapters.infra;

import org.example.domain.events.*;
import org.example.net.Wire;
import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.Command;
import org.example.usecase.handlers.CommandHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.UUID;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 클라이언트 UI는 UiUpdater를 로컬 EventBus에 붙여두면, 서버로부터 들어오는 EventMsg/snapshot에 반응해서 자연스럽게 렌더됨
 * 중요!
 * Client는 Command에 대한 Handler를 등록하지 않음(Handler는 Server 처리)
 * Client의 NetCommandBus는 dispatch() 실행 시 ㅋ서버로 커멘드 전송 역할
 */
public final class NetCommandBus implements CommandBus {
    private static final Logger log = LoggerFactory.getLogger(NetCommandBus.class);
    private final Socket socket;
    private final PrintWriter out;
    private final BufferedReader in;
    private final EventBus clientEventBus; // 클라이언트 측 UiUpdater가 구독
    private final ObjectMapper om = new ObjectMapper()
            .findAndRegisterModules()
            .configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private volatile GameState state; // 서버 스냅샷을 반영
    private volatile boolean running = true;
    private int myPlayerId = 0;

    public NetCommandBus(String host, int port, EventBus localBus) throws IOException {
        this.clientEventBus = localBus;
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
        startReadLoop();
    }

    @Override
    public GameState dispatch(Command command) {
        log.info("========================================================================================================================\ndispatch() command = {}", command);
        try {
            String cmdName = command.getClass().getName();
            var cmdMsg = new Wire.CommandMsg(myPlayerId, cmdName, om.writeValueAsString(command));
            var env = new Wire.Envelope("command", null, UUID.randomUUID().toString(), om.writeValueAsString(cmdMsg));
            String sendMessage = om.writeValueAsString(env);
            synchronized (out) {
                // 동시 출력 보호
                out.println(sendMessage);
            }
            // 반환값은 로컬 state (서버가 스냅샷/이벤트 줄 때 갱신됨)
            return state;
        } catch (Exception e) {
            log.error("[dispatch] send failed", e);
            // UI에 네트워크 에러 알림
            publishOnEdt(new NetworkErrorEvent("Send failed: " + e.getMessage()));
            return state;
        }
    }

    @Override
    public <C extends Command> void register(CommandHandler<C> handler) {
        // 클라이언트는 핸들러를 사용하지 않음 (서버가 처리)
    }

    @Override
    public GameState currentState() {
        return state;
    }

    /**
     * 안전 종료용 (원할 때 호출)
     */
    public void close() {
        running = false;
        try {
            socket.close();
        } catch (IOException ignore) {
        }
    }

    private void startReadLoop() {
        Thread t = new Thread(this::readLoop, "client-read");
        t.setDaemon(true);
        t.start();
    }


    private void readLoop() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                log.info("receiveMessage = " + line);

                Wire.Envelope env;
                try {
                    env = om.readValue(line, Wire.Envelope.class);
                } catch (Exception ex) {
                    log.warn("[readLoop] envelope parse failed, skip. err={}", ex.toString());
                    continue; // 다음 라인 계속
                }
                try {
                    switch (env.type()) {
                        case "welcome" -> {
                            Wire.Welcome w = om.readValue(env.bodyJson(), Wire.Welcome.class);
                            myPlayerId = w.assignedPlayerId();
                        }
                        case "event" -> {
                            Wire.EventMsg em = om.readValue(env.bodyJson(), Wire.EventMsg.class);
                            DomainEvent ev = (DomainEvent) om.readValue(em.eventJson(), Class.forName(em.eventType()));
                            // 클라이언트 로컬 EventBus로 발행 → UiUpdater가 렌더
                            publishOnEdt(ev);
                        }
                        case "snapshot" -> {
                            Wire.SnapshotMsg snap = om.readValue(env.bodyJson(), Wire.SnapshotMsg.class);
                            state = om.readValue(snap.gameStateJson(), GameState.class);
                            log.info("[readLoop] 생성된 state={}", state);
                            // 스냅샷 수신 시에도 주요 패널 재렌더를 원하면 별도 이벤트 발행
                            publishOnEdt(new SnapshotAppliedEvent());
                        }
                        // 서버가 보낸 에러 메시지 UI에 전달
                        case "error" -> {
                            log.warn("[readLoop] error type={}", env.bodyJson());
                            publishOnEdt(new NetworkErrorEvent(env.bodyJson()));
                        }
                        default -> {
                            log.warn("[readLoop] unknown type={}", env.type());
                        }
                    }
                } catch (ClassNotFoundException cnf) {
                    log.error("[readLoop] class not found for event/command on client: {}", cnf.getMessage());
                } catch (Exception ex) {
                    // 개별 메시지 파싱/처리에 실패 → 루프는 계속
                    log.warn("[readLoop] handle failed, skip. err={}", ex.toString());
                }
            }
        } catch (java.net.SocketException | EOFException closed) {
            log.warn("[readLoop] connection closed: {}", closed.toString());
        } catch (IOException io) {
            log.error("[readLoop] IO error: {}", io.toString());
        } finally {
            running = false;
            try {
                socket.close();
            } catch (IOException ignore) {
            }
            // UI에 연결 끊김 알림 (EDT)
            publishOnEdt(new ConnectionLostEvent("Disconnected from server"));
        }
    }

    private void publishOnEdt(DomainEvent ev) {
        // UI 스레드 보장
        javax.swing.SwingUtilities.invokeLater(() -> clientEventBus.publish(ev));
    }
}
