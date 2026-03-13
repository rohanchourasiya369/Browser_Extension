package com.promptguard.controller;

import com.promptguard.model.HeartbeatRequest;
import com.promptguard.service.TamperAlertService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/heartbeat")
public class HeartbeatController {

    private final TamperAlertService tamperAlertService;

    public HeartbeatController(TamperAlertService tamperAlertService) {
        this.tamperAlertService = tamperAlertService;
    }

    @PostMapping
    public String heartbeat(@RequestBody HeartbeatRequest request) {
        tamperAlertService.recordHeartbeat(request.getUserId());
        return "OK";
    }

    @PostMapping("/tamper")
    public String tamper(@RequestBody HeartbeatRequest request) {
        tamperAlertService.handleTamperAlert(
                request.getUserId(),
                request.getEventType()
        );
        return "ALERT_RECEIVED";
    }

    @GetMapping("/status")
    public Object status() {
        return tamperAlertService.getAllHeartbeats();
    }
}