package org.example.domain.events;

import java.util.function.Consumer;

/**
 * EventBus: 도메인 이벤트용 발행/구독(Pub-Sub) 버스
 * 1. publish(event)하면 해당 이벤트 타입을 subscribe 한 콜백이 호출 됨
 * 2. UI는 이걸 구독해 화면을 갱신함
 * ex. DiceRolled 수신 -> 주사위 패널 다시 그리기
 */
public interface EventBus {
    <T extends DomainEvent> void publish(T event);

    <T extends DomainEvent> void subscribe(Class<T> eventType, Consumer<T> handler);
}
