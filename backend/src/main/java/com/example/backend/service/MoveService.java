package com.example.backend.service;

import org.springframework.stereotype.Service;

import com.example.backend.domain.GamePhase;
import com.example.backend.domain.SelectedRoute;
import com.example.backend.dto.move.MoveRequest;
import com.example.backend.dto.move.MoveResponse;
import com.example.backend.exception.GameStateConflictException;
import com.example.backend.exception.GameStoppedException;
import com.example.backend.exception.InvalidGameActionException;
import com.example.backend.service.gamestate.MoveState;
import com.example.backend.service.gamestate.session.GameSession;

import java.util.Random;
import java.util.Arrays;

@Service
public class MoveService {
    Random rand = new Random();

    private CardService cardService;
    private GameSessionManager gameSessionManager;
    public MoveService(CardService cardService, GameSessionManager gameSessionManager) {
        this.cardService = cardService;
        this.gameSessionManager = gameSessionManager;
    }
    
    private void moveAbstract(
        GameSession gameSession,
        MoveRequest request,
        boolean restEndpoint
    ) {
        validateRoute(gameSession, request, restEndpoint);
        
        MoveState moveState = gameSession.getMoveState();
        SelectedRoute selectedRoute = request.getRouteType();

        moveState.setRouteType(selectedRoute);

        moveState.setRandomRouteOptions(null);

        moveState.setRemainingSteps(
            moveState.getRemainingSteps() - 1
        );

        if (moveState.getRemainingSteps() <= 0) {
            moveState.setRemainingSteps(25);

            if (moveState.getCurrentLaps() > moveState.getTotalLaps()) {
                moveState.setStopped(true);
                moveState.setPhase(GamePhase.FINISHED);
            }
        }

        if (moveState.isStopped()) {
            return;
        }

        switch (selectedRoute) {
            case BATTLE, BOSS -> {
                moveState.setPhase(GamePhase.BATTLE);
                gameSession.getBattleState().reset();
            }
            case CARD -> {
                moveState.setPhase(GamePhase.CARD);
                gameSession.getCardDisplay().clear();
                gameSession.getCardLineup().clear();
            }
            case TREASURE -> {
                moveState.setPhase(GamePhase.TREASURE);
                gameSession.getTreasureState().setAppearedTreasure("");
            }
            case SHOP -> {
                moveState.setPhase(GamePhase.SHOP);
                gameSession.getShopState().getDisplay().clear();
                gameSession.getShopState().setOpened(false);
            }
            case REST -> {
                moveState.setPhase(GamePhase.EXPLORE);
            }
        }

    }

    public MoveResponse move(MoveRequest request, String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            moveAbstract(gameSession, request, false);

            SelectedRoute[] nextOptions = 
                gameSession.getMoveState().getPhase() == GamePhase.EXPLORE
                    ? getRandomRouteOptions(gameSession)
                    : new SelectedRoute[0];
            
            return new MoveResponse(
                gameSession.getMoveState().getRouteType(),
                gameSession.getMoveState().getRemainingSteps(),
                gameSession.getMoveState().isStopped(),
                gameSession.getMoveState().getCurrentLaps(),
                gameSession.getMoveState().getTotalLaps(),
                nextOptions,
                "",
                gameSession.getMoveState().getPhase()
            );
        }        
    }

    public MoveResponse restart(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        gameSession.getPlayerState().init("No Name");
        
        gameSession.getMoveState().setStopped(false);
        gameSession.getMoveState().setCurrentLaps(1);
        gameSession.getMoveState().setRouteType(null);

        return new MoveResponse(
            gameSession.getMoveState().getRouteType(),
            gameSession.getMoveState().getRemainingSteps(),
            gameSession.getMoveState().isStopped(),
            gameSession.getMoveState().getCurrentLaps(),
            gameSession.getMoveState().getTotalLaps(),
            this.getRandomRouteOptions(gameSession),
            "",
            gameSession.getMoveState().getPhase()
        );
    }

    public MoveResponse getCurrentMoveState(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            MoveState moveState = gameSession.getMoveState();
            SelectedRoute[] options = new SelectedRoute[0];

            if (moveState.getPhase() == GamePhase.EXPLORE) {
                options = moveState.getRandomRouteOptions();

                if (shouldRegenerate(options, gameSession)) {
                    options = getRandomRouteOptions(gameSession);
                }
            }

            return new MoveResponse(
                gameSession.getMoveState().getRouteType(),
                gameSession.getMoveState().getRemainingSteps(),
                gameSession.getMoveState().isStopped(),
                gameSession.getMoveState().getCurrentLaps(),
                gameSession.getMoveState().getTotalLaps(),
                options,
                "",
                moveState.getPhase()
            );
        }
    }

    public SelectedRoute[] getRandomRouteOptions(GameSession gameSession) {
        SelectedRoute[] route = gameSession.getMoveState().getRouteOptions();
        if(this.cardService.getUnownedCards(gameSession).isEmpty()) {
            SelectedRoute[] newRoute = new SelectedRoute[route.length - 1];
            int index = 0;
            for(SelectedRoute r : route) {
                if(r == SelectedRoute.CARD) {
                    continue;
                }
                newRoute[index] = r;
                index++;
            }
            route = newRoute;
        }
        SelectedRoute[] options = {route[rand.nextInt(route.length)], route[rand.nextInt(route.length)], route[rand.nextInt(route.length)]};
        if (gameSession.getMoveState().getRemainingSteps() == 1) {
            options = new SelectedRoute[] {SelectedRoute.BOSS, SelectedRoute.BOSS, SelectedRoute.BOSS};
        }
        gameSession.getMoveState().setRandomRouteOptions(options);

        
        return options;
    }

    public MoveResponse rest(MoveRequest request, String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            moveAbstract(gameSession, request, true);
            int healAmount = gameSession.getPlayerState().Heal(100);

            return new MoveResponse(
                gameSession.getMoveState().getRouteType(),
                gameSession.getMoveState().getRemainingSteps(),
                gameSession.getMoveState().isStopped(),
                gameSession.getMoveState().getCurrentLaps(),
                gameSession.getMoveState().getTotalLaps(),
                this.getRandomRouteOptions(gameSession),
                "休んで" + healAmount + "回復した！",
                gameSession.getMoveState().getPhase()
            );
        }
    }

    private boolean shouldRegenerate(SelectedRoute[] options, GameSession gameSession) {
        if (options == null) return true;
        if (Arrays.asList(options).contains(SelectedRoute.BOSS) && gameSession.getMoveState().getRemainingSteps() == 1) return true;
        return Arrays.asList(options).contains(SelectedRoute.CARD) && this.cardService.getUnownedCards(gameSession).isEmpty();
    }

    private void validateRoute(
        GameSession gameSession,
        MoveRequest request,
        boolean restEndpoint
    ) {
        MoveState moveState = gameSession.getMoveState();

        // 探索画面でない場合は拒否
        if (moveState.getPhase() != GamePhase.EXPLORE) {
            throw new GameStateConflictException(
                "現在のゲーム状態では移動できません。"
            );
        }

        // 進行上限に達しているなら拒否
        if (moveState.isStopped()) {
            throw new GameStoppedException("ゲームが停止しました。");
        }

        // ルートが指定されていないなら拒否
        if (request == null || request.getRouteType() == null) {
            throw new InvalidGameActionException(
                "ルートが指定されていません。"
            );
        }

        if (moveState.getRandomRouteOptions() == null) {
            getRandomRouteOptions(gameSession);
        }

        SelectedRoute requestedRoute = request.getRouteType();

        // 現在ランダムに表示されているルートに
        // 選択されたルートが含まれるかの判定
        boolean isOffered = Arrays.stream(
            moveState.getRandomRouteOptions()
        ).anyMatch(route -> route == requestedRoute);

        if (!isOffered) {
            throw new InvalidGameActionException(
                "提示されていないルートです。"
            );
        }

        // 選択されたルートがRESTで、
        // 正しいエンドポイントを経由してきているかどうかの判定
        boolean isRest = requestedRoute == SelectedRoute.REST;

        if (restEndpoint != isRest) {
            throw new InvalidGameActionException(
                "ルートとエンドポイントが一致しません。"
            );
        }
    }
}