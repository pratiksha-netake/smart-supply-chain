package com.smartsupply.controller;

import com.smartsupply.service.AlertStreamService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/events")
public class EventStreamController {

    private final AlertStreamService alertStreamService;

    public EventStreamController(AlertStreamService alertStreamService) {
        this.alertStreamService = alertStreamService;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAlerts() {
        return alertStreamService.subscribe();
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("activeSubscribers", alertStreamService.getActiveSubscribers());
    }
}