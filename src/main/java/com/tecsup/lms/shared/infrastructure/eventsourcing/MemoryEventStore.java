package com.tecsup.lms.shared.infrastructure.eventsourcing;

import com.tecsup.lms.shared.domain.event.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j // <--- Gracias a esto podemos usar log.info
@Component
public class MemoryEventStore  implements EventStore{

    private final Map<String, List<DomainEvent>> stores = new ConcurrentHashMap<>();
    private final ApplicationEventPublisher publisher;

    public MemoryEventStore(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void save(String aggregateId, DomainEvent event) {
        // LOG 1: Ver qué estamos guardando
        log.info("💾 [EventStore] Guardando evento para ID {}: {}", aggregateId, event);

        this.stores.computeIfAbsent(aggregateId, key -> new ArrayList<>())
                .add(event);

        publisher.publishEvent(event);
    }

    @Override
    public List<DomainEvent> getEvents(String aggregateId) {
        List<DomainEvent> events = new ArrayList<>(stores.getOrDefault(aggregateId, List.of()));

        // LOG 2: Ver qué estamos recuperando
        log.info("📂 [EventStore] Recuperando {} eventos para ID {}", events.size(), aggregateId);

        return events;
    }
}