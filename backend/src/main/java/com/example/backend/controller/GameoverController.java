package com.example.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.example.backend.dto.Gameover.GameoverResponse;
import com.example.backend.service.GameSessionManager;
import com.example.backend.service.GameoverService;
import com.example.backend.service.SaveService;
import com.example.backend.service.UserPrincipal;

import java.util.Map;

@RestController
public class GameoverController {
    private final GameoverService gameoverService;
    private final SaveService saveService;
    private final GameSessionManager gameSessionManager;

    public GameoverController(
        GameoverService gameoverService,
        SaveService saveService,
        GameSessionManager gameSessionManager
    ) {
        this.gameoverService = gameoverService;
        this.saveService = saveService;
        this.gameSessionManager = gameSessionManager;
    }

    @GetMapping("/gameover")
    public GameoverResponse gameover(
        @RequestHeader("X-Session-Id") String sessionId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        GameoverResponse response = gameoverService.gameover(sessionId);

        // ログインユーザーなら、ランキング登録できるようセッションは残す
        // ゲストは登録できないため、セッションを削除する
        if (principal != null) {
            saveService.deleteByUserId(principal.getUserId());
        } else {
            gameSessionManager.removeGameSession(sessionId);
        }

        return response;
    }

    @PostMapping("/score/register")
    public Map<String, String> registerScore(
        @RequestHeader("X-Session-Id") String sessionId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        gameoverService.registerScore(sessionId, principal);
        gameSessionManager.removeGameSession(sessionId);
        return Map.of("message", "ok");
    }
}
