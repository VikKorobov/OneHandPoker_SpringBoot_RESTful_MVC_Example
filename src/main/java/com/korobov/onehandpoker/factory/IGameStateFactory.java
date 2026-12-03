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
 * Implementations are responsible for validating the supplied
 * parameters and constructing a valid game state model without
 * an assigned game identifier.
 * </p>
 *
 * <p>
 * The factory does not execute game mechanics, perform persistence
 * or communicate with external services.
 * </p>
 *
 * <p>
 * Construction failures are represented using the application's
 * result and error contracts.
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
