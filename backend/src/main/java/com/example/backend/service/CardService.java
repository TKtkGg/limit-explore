package com.example.backend.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Collections;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.example.backend.domain.GamePhase;
import com.example.backend.dto.card.CardRequest;
import com.example.backend.dto.card.CardResponse;
import com.example.backend.dto.card.CardsResponse;
import com.example.backend.exception.GameStateConflictException;
import com.example.backend.exception.InvalidGameActionException;
import com.example.backend.service.gamestate.MoveState;
import com.example.backend.service.gamestate.card.CardListState;
import com.example.backend.service.gamestate.card.CardState;
import com.example.backend.service.gamestate.card.SpecialCardListState;
import com.example.backend.service.gamestate.session.GameSession;

@Service
public class CardService {
    private CardListState cardListState;
    private GameSessionManager gameSessionManager;
    private SpecialCardListState specialCardListState;

    public CardService(GameSessionManager gameSessionManager, CardListState cardListState, SpecialCardListState specialCardListState) {
        this.gameSessionManager = gameSessionManager;
        this.cardListState = cardListState;
        this.specialCardListState = specialCardListState;
    }

    public CardResponse showCards(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            MoveState moveState = gameSession.getMoveState();

            // 選択されたルートがカードでない場合拒否
            if (moveState.getPhase() != GamePhase.CARD) {
                throw new GameStateConflictException(
                    "現在はカードを選択できません。"
                );
            }

            // 表示カードが空の場合に、未所持カードから表示カードをランダムに選定する
            if (gameSession.getCardDisplay().isEmpty()) {
                List<CardState> availableCards = getUnownedCards(gameSession);

                // 未所持カードがない場合は拒否
                if (availableCards.isEmpty()) {
                    throw new InvalidGameActionException(
                        "選択可能なカードがありません。"
                    );
                }

                gameSession.getCardLineup().clear();
                gameSession.getCardLineup().addAll(availableCards);

                Collections.shuffle(gameSession.getCardLineup());

                gameSession.getCardDisplay().addAll(
                    gameSession.getCardLineup().subList(
                        0, 
                        Math.min(3, gameSession.getCardLineup().size())
                    )
                );
            }

            return new CardResponse(
                gameSession.getCardDisplay(),
                null,
                moveState.isDefeatedBoss()
            );
        }
    }

    public CardResponse chooseCard(CardRequest request, String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        synchronized (gameSession) {
            MoveState moveState = gameSession.getMoveState();

            // 選択したルートがCARDでないなら拒否
            if (moveState.getPhase() != GamePhase.CARD) {
                throw new GameStateConflictException(
                    "現在はカードを選択できません。"
                );
            }

            // requestの名前と表示されているカードの名前を比較して、一致するものを取得
            // 表示されていないカードの場合は InvalidGameActionException で拒否
            CardState chosenCard = gameSession.getCardDisplay()
                .stream()
                .filter(card -> card.getName().equals(request.getCardName()))
                .findFirst()
                .orElseThrow(() -> 
                    new InvalidGameActionException(
                        "提示されていないカードです。"
                    )
                );
            
            // すでに保持しているカードなら拒否
            if (gameSession.getPlayerState()
                .getOwnedCards()
                .contains(chosenCard)
            ) {
                throw new InvalidGameActionException(
                    "そのカードはすでに所持しています。"
                );
            }

            boolean bossReward = moveState.isDefeatedBoss();

            gameSession.getPlayerState().addCard(chosenCard);

            gameSession.getCardDisplay().clear();
            gameSession.getCardLineup().clear();

            moveState.setDefeatedBoss(false);
            moveState.setRouteType(null);
            moveState.setPhase(
                bossReward ? GamePhase.PROGRESS : GamePhase.EXPLORE
            );

            return new CardResponse(
                List.of(), 
                chosenCard, 
            false
            );
        }
    }

    public List<CardState> getUnownedCards(GameSession gameSession) {
        if (gameSession.getMoveState().isDefeatedBoss()) {
            return Arrays.stream(this.specialCardListState.getSpecialCardList()).filter(card -> !gameSession.getPlayerState().getOwnedCards().contains(card)).collect(Collectors.toList());
        }
        return Arrays.stream(this.cardListState.getCardList()).filter(card -> !gameSession.getPlayerState().getOwnedCards().contains(card)).collect(Collectors.toList());
    }

    public CardsResponse showOwnedCards(String sessionId) {
        GameSession gameSession = this.gameSessionManager.getRequiredGameSession(sessionId);

        return new CardsResponse(gameSession.getPlayerState().getOwnedCards());
    }
}
