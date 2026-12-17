package com.korobov.onehandpoker.handler;

import java.math.BigDecimal;

import com.korobov.onehandpoker.engine.IGameEngine;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.repository.IGameStateRepository;
import com.korobov.onehandpoker.service.IUserService;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameHandler implements IGameHandler {

    public GameHandler(
        IGameEngine gameEngine,
        IGameStateRepository gameStateRepository,
        IUserService userService
    ) {

    }

    @Override
    public Result<IGameStateModel, IError> play(Long playerId, BigDecimal playerBet) {

        throw new UnsupportedOperationException("Unimplemented method 'play'");
    }

    @Override
    public Result<IGameStateModel, IError> getGame(Long id) {

        throw new UnsupportedOperationException("Unimplemented method 'getGame'");
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> getGames() {

        throw new UnsupportedOperationException("Unimplemented method 'getGames'");
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> getPlayerGames(Long id) {

        throw new UnsupportedOperationException("Unimplemented method 'getPlayerGames'");
    }
}
