package com.medicinalplants.services;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AgentResponseBridge {

    private final Map<String, CompletableFuture<String>> pending =
            new ConcurrentHashMap<>();

    public CompletableFuture<String> register(String conversationId) {
        CompletableFuture<String> future = new CompletableFuture<>();
        pending.put(conversationId, future);
        return future;
    }

    public void completeRequest(String conversationId, String result) {
        CompletableFuture<String> future = pending.remove(conversationId);
        if (future != null) {
            future.complete(result);
        }
    }
}