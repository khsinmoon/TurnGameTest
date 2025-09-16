package org.example.adapters.infra;

import org.example.domain.events.DomainEvent;
import org.example.domain.events.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class SimpleEventBus implements EventBus {
    private static final Logger log = LoggerFactory.getLogger(SimpleEventBus.class);
    private final Map<Class<?>, List<Consumer<?>>> subs = new ConcurrentHashMap<>();

    @Override
    public <T extends DomainEvent> void subscribe(Class<T> eventType, Consumer<T> handler) {
        log.info("subscribe() 이벤트={}, 핸들러={}", eventType.getSimpleName(), handler); // 등록 로그 정도만
        subs.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(handler);
    }

    @Override
    public <T extends DomainEvent> void publish(T event) {
        log.info("[publish()] 이벤트 구독자 탐색 {}", event.getClass().getSimpleName());
        // 구독자 리스트 확보: 이벤트를 구독한 구독자
        List<Consumer<?>> list = subs.getOrDefault(event.getClass(), List.of());

        if (list.isEmpty()) {
            log.info("[publish()] 이벤트 구독자 없음");
            return;
        }

        // 구독자에게 이벤트 발행
        for (Consumer<?> subscriber : list) {
            log.info("[publish()] 이벤트 구독자 발행 {}", event);
            @SuppressWarnings("unchecked")
            Consumer<T> h = (Consumer<T>) subscriber;
            h.accept(event);
        }
    }
}
