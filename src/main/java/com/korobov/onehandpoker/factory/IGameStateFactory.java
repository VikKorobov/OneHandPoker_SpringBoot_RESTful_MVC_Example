package com.korobov.onehandpoker.factory;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

/**
 * Defines the contract for executing the game mechanics of One-Hand Poker.
 *
 * <p>
 * Implementations are responsible for generating the player's hand,
 * evaluating the hand rank and determining the corresponding
 * payout multiplier according to the game rules.
 * </p>
 *
 * <p>
 * The engine delegates the construction of the completed game state
 * model to the game state factory and does not perform persistence
 * or communication with external services.
 * </p>
 */
public interface IGameStateFactory {
    
    /**
     * Creates a completed game model without an assigned game ID.
     *
     * @param playerId the positive player ID.
     * @param playerBet the positive amount wagered.
     * @param playerCards the five distinct cards.
     * @param handRank the evaluated hand.
     * @param payoutMultiplier the non-negative payout multiplier.
     * @return the constructed game model or an error.
     */
    Result<IGameStateModel, IError> create(
            Long playerId,
            BigDecimal playerBet,
            Iterable<CardRecord> playerCards,
            EHandRank handRank,
            BigDecimal payoutMultiplier
    );
}
