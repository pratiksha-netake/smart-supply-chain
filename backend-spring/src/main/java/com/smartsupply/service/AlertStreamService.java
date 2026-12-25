package com.smartsupply.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AlertStreamService {

    private static final Logger log = LoggerFactory.getLogger(AlertStreamService.class);
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L); // keep connection open
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> {
            emitter.complete();
            emitters.remove(emitter);
        });
        emitter.onError(ex -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event()
                .name("CONNECTED")
                .data(Map.of(
                    "message", "Connected to SmartSupply Real-Time Alert Stream",
                    "activeSubscribers", emitters.size(),
                    "timestamp", LocalDateTime.now().toString()
                )));
        } catch (IOException e) {
            emitters.remove(emitter);
        }
        return emitter;
    }

    public void publishEvent(String eventType, Map<String, Object> payload) {
        if (emitters.isEmpty()) return;

        Map<String, Object> envelope = new LinkedHashMap<>(payload);
        envelope.put("eventType", eventType);
        envelope.put("timestamp", LocalDateTime.now().toString());

        List<SseEmitter> dead = new ArrayList<>();
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                    .name(eventType)
                    .data(envelope));
            } catch (IOException | IllegalStateException ex) {
                dead.add(emitter);
            }
        }
        if (!dead.isEmpty()) {
            emitters.removeAll(dead);
            log.debug("Cleaned up {} closed SSE connections", dead.size());
        }
    }

    public int getActiveSubscribers() {
        return emitters.size();
    }
}