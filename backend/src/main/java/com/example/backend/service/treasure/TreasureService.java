package com.example.backend.service.treasure;

import java.util.Random;

import com.example.backend.domain.GamePhase;
import com.example.backend.dto.TreasureResponse;
import com.example.backend.exception.GameStateConflictException;

import org.springframework.stereotype.Service;
import com.example.backend.service.gamestate.session.GameSession;
import com.example.backend.service.GameSessionManager;

@Service
public class TreasureService {
    Random rand = new Random();
    private StatusTreasureService statusTreasureService;
    private EquipmentTreasureService equipmentTreasureService;
    private GameSessionManager gameSessionManager;

    public TreasureService(StatusTreasureService statusTreasureService, EquipmentTreasureService equipmentTreasureService, GameSessionManager gameSessionManager) {
        this.statusTreasureService = statusTreasureService;
        this.equipmentTreasureService = equipmentTreasureService;
        this.gameSessionManager = gameSessionManager;
    }

    public TreasureResponse showTreasure(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            // TREASURE を選択していない場合拒否
            if (gameSession.getMoveState().getPhase() != GamePhase.TREASURE) {
                throw new GameStateConflictException(
                    "現在は宝箱を開けられません。"
                );
            }

            // すでに宝箱が表示されている場合、宝箱の種類の設定は行わない
            if (!gameSession.getTreasureState()
                .getAppearedTreasure()
                .isEmpty()
            ) {
                return new TreasureResponse("宝箱を見つけた！");
            }

            int treasureNum = rand.nextInt(2);

            if(treasureNum == 0) {
                gameSession.getTreasureState().setAppearedTreasure("ステータス宝箱");
            } else {
                gameSession.getTreasureState().setAppearedTreasure("装備宝箱");
            }

            return new TreasureResponse("宝箱を見つけた！");
        }
    }

    public TreasureResponse open(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            // TREASURE を選択していない場合拒否
            if (gameSession.getMoveState().getPhase() != GamePhase.TREASURE) {
                throw new GameStateConflictException(
                    "現在は宝箱を開けられません。"
                );
            }

            // 宝箱の種類が設定されていない場合拒否
            if (gameSession.getTreasureState().getAppearedTreasure().isEmpty()) {
                throw new GameStateConflictException(
                    "開けられる宝箱がありません。"
                );
            }

            String message;

            if (gameSession.getTreasureState().getAppearedTreasure().equals("ステータス宝箱")) {
                message = statusTreasureService.open(gameSession);
            } else {
                message = equipmentTreasureService.open(gameSession);
            }

            gameSession.getTreasureState().setAppearedTreasure("");

            gameSession.getMoveState().setRouteType(null);
            gameSession.getMoveState().setPhase(GamePhase.EXPLORE);

            return new TreasureResponse(message);
        }
    }
}
