package com.example.backend.service.gamestate;

import java.util.UUID;

import com.example.backend.domain.BattleChoice;

public class BattleState {
    private int currentTurns;
    private int damageToPlayer;
    private int damageToEnemy;
    private int healAmount;
    private boolean started;
    private boolean finished;
    private BattleChoice playerChoice;
    private BattleChoice enemyChoice;
    private UUID battleId;

    public BattleState() {
        this.currentTurns = 0;
        this.damageToPlayer = 0;
        this.damageToEnemy = 0;
        this.healAmount = 0;
        this.started = false;
        this.finished = false;
        this.playerChoice = null;
        this.enemyChoice = null;
        this.battleId = null;
    }

    public int getCurrentTurns() {
        return currentTurns;
    }
    public int getDamageToPlayer() {
        return damageToPlayer;
    }
    public int getDamageToEnemy() {
        return damageToEnemy;
    }
    public int getHealAmount() {
        return healAmount;
    }
    public boolean getStarted() {
        return started;
    }
    public boolean getFinished() {
        return finished;
    }
    public BattleChoice getPlayerChoice() {
        return playerChoice;
    }
    public BattleChoice getEnemyChoice() {
        return enemyChoice;
    }
    public UUID getBattleId() {
        return battleId;
    }

    public void setCurrentTurns(int currentTurns) {
        this.currentTurns = currentTurns;
    }
    public void setDamageToPlayer(int damageToPlayer) {
        this.damageToPlayer = damageToPlayer;
    }
    public void setDamageToEnemy(int damageToEnemy) {
        this.damageToEnemy = damageToEnemy;
    }
    public void setHealAmount(int healAmount) {
        this.healAmount = healAmount;
    }
    public void setPlayerChoice(BattleChoice playerChoice) {
        this.playerChoice = playerChoice;
    }
    public void setEnemyChoice(BattleChoice enemyChoice) {
        this.enemyChoice = enemyChoice;
    }
    public void setStarted(boolean started) {
        this.started = started;
    }
    public void setFinished(boolean finished) {
        this.finished = finished;
    }
    public void setBattleId(UUID battleId) {
        this.battleId = battleId;
    }

    public void reset() {
        this.currentTurns = 0;
        this.damageToPlayer = 0;
        this.damageToEnemy = 0;
        this.healAmount = 0;
        this.started = false;
        this.finished = false;
        this.playerChoice = null;
        this.enemyChoice = null;
        this.battleId = null;
    }
}
