package com.example.backend.service;

import org.springframework.stereotype.Service;

import com.example.backend.dto.equipment.EquipmentRequest;
import com.example.backend.dto.equipment.EquipmentResponse;
import com.example.backend.dto.status.StatusResponse;
import com.example.backend.exception.InvalidGameActionException;
import com.example.backend.service.gamestate.equipment.EquipmentState;
import com.example.backend.service.gamestate.session.GameSession;

@Service
public class StatusService {
    private GameSessionManager gameSessionManager;
    public StatusService(GameSessionManager gameSessionManager) {
        this.gameSessionManager = gameSessionManager;
    }
    public StatusResponse status(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);
        
        return new StatusResponse(gameSession.getPlayerState().getName(), gameSession.getPlayerState().getLevel(), gameSession.getPlayerState().getMaxHp(), gameSession.getPlayerState().getHp(), gameSession.getPlayerState().getOriginalAtk(), gameSession.getPlayerState().getAtk(), gameSession.getPlayerState().getDef(), gameSession.getPlayerState().getSpd(), gameSession.getPlayerState().getExp(), gameSession.getPlayerState().getNextLevelExp(), gameSession.getPlayerState().getGold(), gameSession.getPlayerState().getEquipment(), gameSession.getPlayerState().getOwnedEquipmentList(), gameSession.getPlayerState().getOwnedCards(), gameSession.getPlayerState().getOwnedItems());
    }

    public EquipmentResponse equipment(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        return new EquipmentResponse(gameSession.getPlayerState().getOwnedEquipmentList(), gameSession.getPlayerState().getEquipment());
    }

    public EquipmentResponse changeEquipment(EquipmentRequest request, String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        // requestの名前と自身の保有装備を比較して、一致するものを取得
        // 保有していない装備の場合は InvalidGameActionException で拒否
        EquipmentState equipment = 
            gameSession.getPlayerState()
            .getOwnedEquipmentList()
            .stream()
            .filter(item ->
                item.getName().equals(request.getName())
            )
            .findFirst()
            .orElseThrow(() -> 
                new InvalidGameActionException(
                    "所持していない装備です。"
                )
            );
        
        gameSession.getPlayerState().setEquipment(equipment);

        return new EquipmentResponse(
            gameSession.getPlayerState().getOwnedEquipmentList(), 
            gameSession.getPlayerState().getEquipment()
        );
    }
}