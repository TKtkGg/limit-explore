package com.example.backend.config;

import java.io.IOException;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

import com.example.backend.service.GameRateLimiter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// OncePerRequestFilter は、SpringのHTTP Filterを作るための基底クラス
// Controllerより前にHTTPリクエストを検査することができる
public class GameRateLimitFilter extends OncePerRequestFilter {

    // レート制限対象にするゲームAPI
    private static final Set<String> GAME_PATHS = Set.of(
        "/move",
        "/move/rest",
        "/move/status",
        "/battle",
        "/battle/action",
        "/treasure",
        "/treasure/open",
        "/shop",
        "/shop/buy",
        "/status",
        "/equipment",
        "/equipment/change",
        "/card",
        "/cards",
        "/card/choose",
        "/items",
        "/gameover",
        "/progress",
        "/progress/continue",
        "/save",
        "/score/register",
        "/ranking"
    );

    private static final String INVALID_BUCKET = "invalid";

    private final GameRateLimiter gameRateLimiter;
    private final UrlPathHelper urlPathHelper = new UrlPathHelper();

    public GameRateLimitFilter(GameRateLimiter gameRateLimiter) {
        this.gameRateLimiter = gameRateLimiter;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        String bucket = resolveBucket(request);

        if (INVALID_BUCKET.equals(bucket)) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                "{\"message\":\"不正なURLです。\"}"
            );
            return;
        }

        // 問題ないため、Controllerへ処理を到達させる filterChain.doFilter を呼び出す。
        if (bucket == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientKey = request.getRemoteAddr();

        boolean allowed = "start".equals(bucket)
            ? gameRateLimiter.allowStart(clientKey)
            : gameRateLimiter.allowGame(clientKey);

        // レート制限時の処理
        if (!allowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(
                "Retry-After",
                String.valueOf(gameRateLimiter.getRetryAfterSeconds())
            );
            response.setContentType(("application/json"));
            response.getWriter().write(
                "{\"message\":\"リクエストが多すぎます。しばらくしてから再試行してください。\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveBucket(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return null;
        }

        final String path;

        try {
            // URLエンコードのデコードを行う
            path = urlPathHelper.getPathWithinApplication(request);
        } catch (IllegalArgumentException exception) {
            return INVALID_BUCKET;
        }

        if ("POST".equalsIgnoreCase(request.getMethod())
            && "/start".equals(path)
        ) {
            return "start";
        }

        if (GAME_PATHS.contains(path)) {
            return "game";
        }

        return null;
    }
}
