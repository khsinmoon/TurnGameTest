package org.example.adapters.infra;

import org.example.domain.events.DomainEvent;
import org.example.domain.events.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class NetEventBus implements EventBus {
    private static final Logger log = LoggerFactory.getLogger(SimpleEventBus.class);
    private final Map<Class<?>, List<Consumer<? super DomainEvent>>> subs = new ConcurrentHashMap<>();

    @Override
    public <T extends DomainEvent> void subscribe(Class<T> eventType, Consumer<T> handler) {
        log.info("subscribe() 이벤트={}, 핸들러={}", eventType.getSimpleName(), handler); // 등록 로그 정도만
        // 저장 시점에 래핑해서 타입 안전 보장
        Consumer<? super DomainEvent> boxedHandler = (DomainEvent e) -> handler.accept(eventType.cast(e));
        subs.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(boxedHandler);
    }

    @Override
    public void publish(DomainEvent ev) {
        System.out.println();
        Class<? extends DomainEvent> evType = ev.getClass();
        log.info("[publish()] 이벤트 구독자 탐색 {}", evType.getSimpleName());

        // 이미 호출한 핸들러 추적 (동일 핸들러 중복 호출 방지)
        Set<Consumer<? super DomainEvent>> called = Collections.newSetFromMap(new IdentityHashMap<>());

        // 1) 정확히 같은 타입 구독자 호출
        List<Consumer<? super DomainEvent>> exact = subs.getOrDefault(evType, List.of());
        if (exact.isEmpty()) {
            log.info("[publish()] 구독자 이벤트 없음 {}", ev);
        }
        for (Consumer<? super DomainEvent> h : exact) {
            log.info("[publish()] 구독자 이벤트 발행 {}", ev);
            // 구독자에게 이벤트 발행
            h.accept(ev);
            called.add(h);
        }

        // 2) 상위 타입/인터페이스 구독자 호출 (예: DomainEvent.class)
        for (Map.Entry<Class<?>, List<Consumer<? super DomainEvent>>> e : subs.entrySet()) {
            Class<?> classKey = e.getKey();

            boolean isDifferentType = classKey != evType;                        // 정확히 같은 클래스가 아니면 true
            boolean isSuperclassOrInterface = classKey.isAssignableFrom(evType); // classKey가 evType의 상위/인터페이스면 true

            if (isDifferentType && isSuperclassOrInterface) {
                for (Consumer<? super DomainEvent> h : e.getValue()) {
                    // 이미 exact에서 호출된 핸들러는 건너 뜀
                    if (called.add(h)) {
                        log.info("[publish()] super/interface({}) → {}", classKey.getSimpleName(), ev);
                        h.accept(ev);
                    }
                }
            }
        }
    }
}
