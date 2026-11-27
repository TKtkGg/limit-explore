package com.example.backend.service.gamestate.session;

import com.example.backend.service.gamestate.character.PlayerState;
import com.example.backend.service.gamestate.MoveState;
import com.example.backend.service.gamestate.BattleState;
import com.example.backend.service.gamestate.treasure.TreasureState;
import com.example.backend.service.gamestate.shop.ShopState;
import com.example.backend.service.gamestate.card.CardState;
import com.example.backend.service.gamestate.character.EnemyState;

import java.util.List;
import java.util.ArrayList;

public class GameSession {
    private String sessionId;
    private PlayerState playerState;
    private MoveState moveState;
    private BattleState battleState;
    private TreasureState treasureState;
    private ShopState shopState;
    private EnemyState enemyState;
    private List<CardState> cardLineup = new ArrayList<>();
    private List<CardState> cardDisplay = new ArrayList<>();

    private Integer ownerUserId;
    private GameSessionStatus status = GameSessionStatus.ACTIVE;
    private Integer finalScore;


    public GameSession(
        String sessionId,
        Integer ownerUserId,
        PlayerState playerState,
        MoveState moveState,
        BattleState battleState,
        TreasureState treasureState,
        ShopState shopState,
        EnemyState enemyState
    ) {
        this.sessionId = sessionId;
        this.ownerUserId = ownerUserId;
        this.playerState = playerState;
        this.moveState = moveState;
        this.battleState = battleState;
        this.treasureState = treasureState;
        this.shopState = shopState;
        this.enemyState = enemyState;
    }

    protected GameSession() {}

    public String getSessionId() {
        return sessionId;
    }

    public Integer getOwnerUserId() {
        return ownerUserId;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public MoveState getMoveState() {
        return moveState;
    }

    public BattleState getBattleState() {
        return battleState;
    }

    public TreasureState getTreasureState() {
        return treasureState;
    }

    public ShopState getShopState() {
        return shopState;
    }

    public EnemyState getEnemyState() {
        return enemyState;
    }

    public List<CardState> getCardLineup() {
        return cardLineup;
    }

    public List<CardState> getCardDisplay() {
        return cardDisplay;
    }

    public GameSessionStatus getStatus() {
        return status;
    }

    public Integer getFinalScore() {
        return finalScore;
    }


    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }
    
    public void setMoveState(MoveState moveState) {
        this.moveState = moveState;
    }


    public boolean belongsTo(Integer userId) {
        return ownerUserId != null && ownerUserId.equals(userId);
    }

    public synchronized void markFinished(int score) {
        if (status == GameSessionStatus.ACTIVE) {
            this.finalScore = score;
            this.status = GameSessionStatus.FINISHED;
        }
    }

    public synchronized void markScoreRegistered() {
        if (status != GameSessionStatus.FINISHED) {
            throw new IllegalStateException("ゲーム結果が確定していません。");
        }

        this.status = GameSessionStatus.SCORE_REGISTERED;
    }

}
