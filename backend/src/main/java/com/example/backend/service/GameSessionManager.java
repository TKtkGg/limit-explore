package com.example.backend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.example.backend.service.gamestate.session.GameSession;
import com.example.backend.service.gamestate.character.PlayerState;
import com.example.backend.service.gamestate.MoveState;
import com.example.backend.service.gamestate.BattleState;
import com.example.backend.service.gamestate.treasure.TreasureState;
import com.example.backend.service.gamestate.shop.ShopState;
import com.example.backend.service.gamestate.equipment.EquipmentListState;
import com.example.backend.exception.GameSessionCapacityExceededException;
import com.example.backend.exception.SessionNotFoundException;
import com.example.backend.service.gamestate.character.EnemyState;
import com.example.backend.domain.EnemyType;

@Service
public class GameSessionManager {
    private Map<String, ManagedGameSession> gameSessions = new ConcurrentHashMap<>();

    private final int maxSessions;
    private final Duration idleTimeout;

    public GameSessionManager(
        // application.propertiesなどのSpringの設定環境を参照している。 
        // @Valueは外部設定をBeanへ注入する
        @Value("${game.session.max-count:200}") int maxSessions,
        @Value("${game.session.idle-timeout:30m}") Duration idleTimeout
    ) {
        if (maxSessions <= 0) {
            throw new IllegalArgumentException("game.session.max-count must be positive");
        }

        if (idleTimeout.isZero() || idleTimeout.isNegative()) {
            throw new IllegalArgumentException("game.session.idle-timeout must be positive");
        }

        this.maxSessions = maxSessions;
        this.idleTimeout = idleTimeout;
    }

    public GameSession createGameSession(String sessionId) {
        return createGameSession(sessionId, null);
    }

    // synchronized を使うことで、同時実行による問題を解決
    public synchronized GameSession createGameSession(
        String sessionId,
        Integer ownerUserId
    ) {
        validateSessionId(sessionId);
        cleanupExpiredSessions(Instant.now());

        if (!gameSessions.containsKey(sessionId)
            && gameSessions.size() >= maxSessions
        ) {
            throw new GameSessionCapacityExceededException();
        }

        GameSession gameSession = new GameSession(
            sessionId,
            ownerUserId,
            new PlayerState(new EquipmentListState()),
            new MoveState(),
            new BattleState(),
            new TreasureState(),
            new ShopState(),
            new EnemyState(
                "スライム",
                1,
                100,
                100,
                10,
                10,
                10,
                0,
                100,
                "/img/enemy/slime.png",
                1,
                10,
                EnemyType.NORMAL
            )
        );

        gameSessions.put(
            sessionId,
            new ManagedGameSession(gameSession, Instant.now())
        );

        return gameSession;
    }

    public GameSession getGameSession(String sessionId) {
        validateSessionId(sessionId);

        ManagedGameSession managedSession = gameSessions.get(sessionId);

        if (managedSession == null) {
            return null;
        }

        Instant now = Instant.now();

        if (managedSession.isExpired(now, idleTimeout)) {
            gameSessions.remove(sessionId, managedSession);
            return null;
        }

        managedSession.touch(now);
        return managedSession.getGameSession();
    }

    public synchronized void removeGameSession(String sessionId) {
        validateSessionId(sessionId);
        gameSessions.remove(sessionId);
    }

    public GameSession getRequiredGameSession(String sessionId) {
        GameSession gameSession = getGameSession(sessionId);

        if (gameSession == null) {
            throw new SessionNotFoundException();
        }

        return gameSession;
    }

    public GameSession getRequiredOwnedGameSession(
        String sessionId,
        Integer userId
    ) {
        GameSession gameSession = getRequiredGameSession(sessionId);

        if (!gameSession.belongsTo(userId)) {
            throw new SessionNotFoundException();
        }

        return gameSession;
    }

    public synchronized void putGameSession(GameSession gameSession) {
        if (gameSession == null) {
            throw new IllegalArgumentException("gameSession must not be null");
        }

        String sessionId = gameSession.getSessionId();
        validateSessionId(sessionId);
        cleanupExpiredSessions(Instant.now());

        if (!gameSessions.containsKey(sessionId)
            && gameSessions.size() >= maxSessions
        ) {
            throw new GameSessionCapacityExceededException();
        }

        gameSessions.put(
            sessionId,
            new ManagedGameSession(gameSession, Instant.now())
        );
    }

    @Scheduled(fixedDelayString = "${game.session.cleanup-delay-ms:60000}")
    public synchronized void cleanupExpiredSessions() {
        cleanupExpiredSessions(Instant.now());
    }

    private void cleanupExpiredSessions(Instant now) {
        gameSessions.entrySet().removeIf(entry -> 
            entry.getValue().isExpired(now, idleTimeout)
        );
    }

    private void validateSessionId(String sessionId) {
        if (sessionId == null || sessionId.length() != 36) {
            throw new SessionNotFoundException();
        }

        try {
            UUID.fromString(sessionId);
        } catch (IllegalArgumentException exception) {
            throw new SessionNotFoundException();
        }
    }

    // ゲーム状態と管理用の情報をひとまとめにするためのクラス
    // static をつけることで、ManagedGameSession → GameSessionManager のような関係を持たせない。
    private static class ManagedGameSession {
        private final GameSession gameSession;

        // volatile は、他のスレッドに常に新しい値を提供するためにつける
        private volatile Instant lastAccessAt;

        private ManagedGameSession(
            GameSession gameSession,
            Instant lastAccessAt
        ) {
            this.gameSession = gameSession;
            this.lastAccessAt = lastAccessAt;
        }

        private GameSession getGameSession() {
            return gameSession;
        }

        private void touch(Instant accessAt) {
            this.lastAccessAt = accessAt;
        }

        private boolean isExpired(
            Instant now,
            Duration idleTimeout
        ) {
            return !lastAccessAt.plus(idleTimeout).isAfter(now);
        }
    }
}
