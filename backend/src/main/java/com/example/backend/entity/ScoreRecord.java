package com.example.backend.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "score_record")
public class ScoreRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "game_session_id",
        nullable = false,
        unique = true,
        updatable = false
    )
    private String gameSessionId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "player_name", nullable = false, length = 20)
    private String playerName;

    @Column(name = "score", nullable = false)
    private int score;

    @Column(name = "level", nullable = false)
    private int level;

    @Column(name = "played_at", nullable = false, updatable = false)
    private Instant playedAt;

    public ScoreRecord(Integer userId, String gameSessionId, String playerName, int score, int level, Instant playedAt) {
        this.userId = userId;
        this.gameSessionId = gameSessionId;
        this.playerName = playerName;
        this.score = score;
        this.level = level;
        this.playedAt = playedAt;
    }

    protected ScoreRecord() {}

    public Integer getUserId() {
        return userId;
    }

    public String getGameSessionId() {
        return gameSessionId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getScore() {
        return score;
    }
    
    public int getLevel() {
        return level;
    }

    public Instant getPlayedAt() {
        return playedAt;
    }
}
