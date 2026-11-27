package com.example.backend.service;

import com.example.backend.dto.Gameover.GameoverResponse;
import com.example.backend.service.gamestate.session.GameSession;
import com.example.backend.service.gamestate.session.GameSessionStatus;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.example.backend.entity.ScoreRecord;
import com.example.backend.exception.GameStateConflictException;
import com.example.backend.exception.InvalidGameActionException;
import com.example.backend.exception.SessionNotFoundException;

import java.time.Instant;
import com.example.backend.repository.ScoreRecordRepository;

@Service
public class GameoverService {
    private GameSessionManager gameSessionManager;
    private ScoreRecordRepository scoreRecordRepository;
    private ScoreService scoreService;

    public GameoverService(GameSessionManager gameSessionManager, ScoreRecordRepository scoreRecordRepository, ScoreService scoreService) {
        this.gameSessionManager = gameSessionManager;
        this.scoreRecordRepository = scoreRecordRepository;
        this.scoreService = scoreService;
    }

    public GameoverResponse gameover(
        String sessionId,
        UserPrincipal principal
    ) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        // セーブデータの所有者が null でないにも関わらず、
        // principal か gameSession に userId が紐づいていない場合
        if (gameSession.getOwnerUserId() != null
            && (principal == null || !gameSession.belongsTo(principal.getUserId()))
        ) {
            throw new SessionNotFoundException();
        }

        synchronized (gameSession) {
            // データが ACTIVE の場合
            if (gameSession.getStatus() == GameSessionStatus.ACTIVE) {
                if (!isTerminal(gameSession)) {
                    throw new GameStateConflictException(
                        "ゲームが終了していません。"
                    );
                }

                int score = scoreService.calculateScore(gameSession);
                gameSession.markFinished(score);
            }

            boolean scoreRegistered = gameSession.getStatus() == GameSessionStatus.SCORE_REGISTERED;
            boolean scoreEligible = principal != null && gameSession.belongsTo(principal.getUserId());

            return new GameoverResponse(
                gameSession.getFinalScore(),
                scoreRegistered,
                scoreEligible
            );
        }
    }

    @Transactional 
    public void registerScore(String sessionId, UserPrincipal principal) {
        if (principal == null) {
            throw new InvalidGameActionException(
                "ログインが必要です。"
            );
        }

        GameSession gameSession = gameSessionManager.getRequiredOwnedGameSession(sessionId, principal.getUserId());

        synchronized (gameSession) {
            // すでにランキング登録済みの場合返却
            if (gameSession.getStatus() == GameSessionStatus.SCORE_REGISTERED) {
                return;
            }

            // データ状態が FINISHED でない場合
            if (gameSession.getStatus() != GameSessionStatus.FINISHED) {
                throw new GameStateConflictException(
                    "ゲーム終了後のみ登録できます。"
                );
            }

            // すでにスコアを登録している場合
            if (scoreRecordRepository.existsByGameSessionId(gameSession.getSessionId())) {
                throw new GameStateConflictException(
                    "このゲーム結果は登録済みです。"
                );
            }

            ScoreRecord scoreRecord = new ScoreRecord(
                principal.getUserId(),
                gameSession.getSessionId(),
                gameSession.getPlayerState().getName(),
                gameSession.getFinalScore(),
                gameSession.getPlayerState().getLevel(),
                Instant.now()
            );

            scoreRecordRepository.saveAndFlush(scoreRecord);
            gameSession.markScoreRegistered();
        }
    }

    // ゲーム終了判定
    private boolean isTerminal(GameSession gameSession) {
        return gameSession.getMoveState().getCleared()
            || gameSession.getMoveState().isStopped()
            || !gameSession.getPlayerState().isAlive();
    }

}
