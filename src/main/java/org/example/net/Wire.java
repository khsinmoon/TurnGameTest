package org.example.net;

//직렬화는 Jackson ObjectMapper로 readValue()/writeValueAsString(...) 사용.

/**
 * [권한/턴 검증을 위한 얇은 규칙]
 * 1.서버에서만 검증:
 * - command.playerId 가 현재 턴 플레이어인지 체크
 * - 금지 상태(GAME_OVER 등)에서의 입력 거부
 * 2. 서버에서만 명령 실행:
 * - 기존 SimpleCommandBus.dispatch() 호출
 * - 이후 EventBus.publish() 는 서버 인스턴스가 받고, 그 이벤트를 네트워크로 브로드캐스트
 *
 */
public final class Wire {
    //CommandMsg: 클라이언트 → 서버 (누가 어떤 커맨드를 보냈는지)
    public record CommandMsg(int playerId, String commandType, String commandJson) {
    }

    //EventMsg: 서버 → 모든 클라이언트 (서버에서 발생한 도메인 이벤트)
    public record EventMsg(String eventType, String eventJson) {
    }

    //SnapshotMsg: 서버 → 모든 클라이언트 (주기/상황에 따른 전체 상태 스냅샷—재동기화 안전망)
    public record SnapshotMsg(String gameStateJson) {
    }

    //Hello/Welcome: 접속 시 플레이어 배정
    public record Hello(String playerName) {
    }

    public record Welcome(int assignedPlayerId) {
    }

    //
    public record Envelope(String type, String subType, String correlationId, String bodyJson) {
    }

    //
    public record ErrorMsg(String message) {
    }
}
