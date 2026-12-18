package com.korobov.onehandpoker.factory;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.GameStateModel;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameStateFactory implements IGameStateFactory {

    @Override
    public Result<IGameStateModel, IError> create(
        Long playerId,
        BigDecimal playerBet,
        Iterable<CardRecord> playerCards,
        BigDecimal payoutMultiplier
    ) {

        return GameStateModel.create(
            playerId,
            playerCards,
            playerBet,
            payoutMultiplier
        );
    }
}
