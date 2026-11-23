package com.example.backend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.service.GameSessionManager;
import com.example.backend.service.StartService;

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
    public Map<String, String> start(@RequestBody @Valid StartRequest request) {
        String sessionId = UUID.randomUUID().toString();

        this.gameSessionManager.createGameSession(sessionId);

        try {
            startService.start(request.getName().trim(), sessionId);
        } catch (RuntimeException exception) {
            gameSessionManager.removeGameSession(sessionId);
            throw exception;
        }
        
        return Map.of("sessionId", sessionId);
    }
}
