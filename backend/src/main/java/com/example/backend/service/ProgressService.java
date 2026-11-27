package com.example.backend.service;

import org.springframework.stereotype.Service;

import com.example.backend.service.gamestate.MoveState;
import com.example.backend.service.gamestate.session.GameSession;
import com.example.backend.domain.GamePhase;
import com.example.backend.dto.ProgressResponse;
import com.example.backend.exception.GameStateConflictException;
import com.example.backend.exception.SessionNotFoundException;

@Service
public class ProgressService {
    private GameSessionManager gameSessionManager;
    private ScoreService scoreService;

    public ProgressService(GameSessionManager gameSessionManager, ScoreService scoreService) {
        this.gameSessionManager = gameSessionManager;
        this.scoreService = scoreService;
    }

    public ProgressResponse getProgress(String sessionId) {
        GameSession gameSession = gameSessionManager.getRequiredGameSession(sessionId);

        // 進行確認のフェーズでない場合拒否
        if (gameSession.getMoveState().getPhase() != GamePhase.PROGRESS) {
            throw new GameStateConflictException(
                "現在は進行確認できません。"
            );
        }

        int score = scoreService.calculateScore(gameSession);

        return new ProgressResponse(
            score,
            gameSession.getMoveState().getCleared(),
            gameSession.getPlayerState()
        );
    }

    public void continueProgress(String sessionId, Integer userId) {
        GameSession gameSession = gameSessionManager.getRequiredGameSession(sessionId);

        if (gameSession.getOwnerUserId() != null
            && !gameSession.belongsTo(userId)
        ) {
            throw new SessionNotFoundException();
        }

        synchronized (gameSession) {
            MoveState moveState = gameSession.getMoveState();

            // 進行確認のフェーズでない場合拒否
            if (moveState.getPhase() != GamePhase.PROGRESS) {
                throw new GameStateConflictException(
                    "現在は次のラップへ進めません。"
                );
            }

            // すでにクリア済みの場合拒否
            if (moveState.getCleared()) {
                throw new GameStateConflictException(
                    "すでにゲームをクリアしています。"
                );
            }

            // 最終ラップ以上である場合拒否
            if (moveState.getCurrentLaps() >= moveState.getTotalLaps()) {
                throw new GameStateConflictException(
                    "これ以上進行できません。"
                );
            }

            moveState.setCurrentLaps(moveState.getCurrentLaps() + 1);
            moveState.setRemainingSteps(25);
            moveState.setStopped(false);
            moveState.setDefeatedBoss(false);
            moveState.setRouteType(null);
            moveState.setRandomRouteOptions(null);
            moveState.setPhase(GamePhase.EXPLORE);
        }
    }
}
