package com.example.backend.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.service.GameSessionManager;
import com.example.backend.service.StartService;
import com.example.backend.service.UserPrincipal;

import jakarta.validation.Valid;

import com.example.backend.dto.StartRequest;

import java.util.Map;
import java.util.UUID;

@RestController
public class StartController {
    private final StartService startService;
    private final GameSessionManager gameSessionManager;

    public StartController(StartService startService, GameSessionManager gameSessionManager) {
        this.startService = startService;
        this.gameSessionManager = gameSessionManager;
    }

    @PostMapping("/start")
    public Map<String, String> start(
        @RequestBody @Valid StartRequest request,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        String sessionId = UUID.randomUUID().toString();

        Integer ownerUserId = principal == null ? null : principal.getUserId();

        this.gameSessionManager.createGameSession(sessionId, ownerUserId);

        try {
            startService.start(request.getName().trim(), sessionId);
        } catch (RuntimeException exception) {
            gameSessionManager.removeGameSession(sessionId);
            throw exception;
        }
        
        return Map.of("sessionId", sessionId);
    }
}
