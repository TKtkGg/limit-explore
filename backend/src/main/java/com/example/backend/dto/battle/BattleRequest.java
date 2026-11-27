package com.example.backend.dto.battle;

import java.util.UUID;

import com.example.backend.domain.BattleChoice;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BattleRequest {

    @NotNull
    BattleChoice playerChoice;

    @Size(max = 50)
    String itemName;

    @NotNull
    private UUID battleId;

    @NotNull
    @Min(0)
    private Integer expectedTurn;

    public BattleRequest() {}

    public BattleRequest(BattleChoice playerChoice, String itemName) {
        this.playerChoice = playerChoice;
        this.itemName = itemName;
    }

    public BattleChoice getPlayerChoice() {
        return playerChoice;
    }
    
    public String getItemName() {
        return itemName;
    }

    public UUID getBattleId() {
        return battleId;
    }

    public Integer getExpectedTurn() {
        return expectedTurn;
    }

    public void setPlayerChoice(BattleChoice playerChoice) {
        this.playerChoice = playerChoice;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public void setBattleId(UUID battleId) {
        this.battleId = battleId;
    }

    public void setExpectedTurn(Integer expectedTurn) {
        this.expectedTurn = expectedTurn;
    }
}
