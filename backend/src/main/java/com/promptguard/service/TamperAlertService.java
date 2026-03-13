package com.promptguard.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TamperAlertService {

    private final Map<String, LocalDateTime> lastHeartbeat
            = new ConcurrentHashMap<>();
    private final Map<String, Boolean> alertSent
            = new ConcurrentHashMap<>();

    public void recordHeartbeat(String userId) {
        lastHeartbeat.put(userId, LocalDateTime.now());
        alertSent.put(userId, false);
        System.out.println("💓 Heartbeat: " + userId);
    }

    @Async
    public void handleTamperAlert(String userId, String eventType) {
        printAlert(userId, eventType);
    }

    @Scheduled(fixedDelay = 60000)
    public void checkOfflineUsers() {
        System.out.println("🔍 Checking offline users... total: " + lastHeartbeat.size());
        if (lastHeartbeat.isEmpty()) return;

        LocalDateTime twoMinAgo = LocalDateTime.now().minusMinutes(2);

        lastHeartbeat.forEach((userId, lastSeen) -> {
            System.out.println("👤 User: " + userId + " | Last: " + lastSeen + " | 2min ago: " + twoMinAgo);
            boolean alreadyAlerted = alertSent.getOrDefault(userId, false);
            if (lastSeen.isBefore(twoMinAgo) && !alreadyAlerted) {
                alertSent.put(userId, true);
                printAlert(userId, "HEARTBEAT_MISSING");
            }
        });
    }

    private void printAlert(String userId, String reason) {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println(  "║   🚨 SECURITY ALERT — PromptGuard       ║");
        System.out.println(  "╠══════════════════════════════════════════╣");
        System.out.println(  "║  User   : " + userId);
        System.out.println(  "║  Reason : " + reason);
        System.out.println(  "║  Time   : " + LocalDateTime.now());
        System.out.println(  "╚══════════════════════════════════════════╝\n");
    }

    public Map<String, LocalDateTime> getAllHeartbeats() {
        return lastHeartbeat;
    }
}