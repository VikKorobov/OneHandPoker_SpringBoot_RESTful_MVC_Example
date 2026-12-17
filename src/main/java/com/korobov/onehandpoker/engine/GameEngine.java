package com.korobov.onehandpoker.engine;

import java.math.BigDecimal;

import com.korobov.onehandpoker.factory.IGameStateFactory;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameEngine implements IGameEngine {

    public GameEngine(IGameStateFactory gameStateFactory) {

    }

    @Override
    public Result<IGameStateModel, IError> play(Long playerId, BigDecimal playerBet) {

        throw new UnsupportedOperationException("Unimplemented method 'play'");
    }
}
