package com.korobov.onehandpoker.factory;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

/**
 * Defines the contract for constructing completed game state models.
 *
 * <p>
 * Implementations are responsible for constructing valid game state
 * models from the results of a completed game simulation.
 * </p>
 *
 * <p>
 * The factory does not execute game mechanics, assign persistent
 * game identifiers or perform persistence operations.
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
     * @param playerPayout the non-negative gross payout.
     * @param playerNetProfit the net profit, which may be negative if the player lost money.
     * @return the constructed game model or an error.
     */
    Result<IGameStateModel, IError> create(
            Long playerId,
            BigDecimal playerBet,
            Iterable<CardRecord> playerCards,
            EHandRank handRank,
            BigDecimal payoutMultiplier,
            BigDecimal playerPayout,
            BigDecimal playerNetProfit
    );
}
