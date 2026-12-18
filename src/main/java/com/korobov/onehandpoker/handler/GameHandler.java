package com.korobov.onehandpoker.handler;

import java.math.BigDecimal;

import com.korobov.onehandpoker.engine.IGameEngine;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.repository.CasinoStats;
import com.korobov.onehandpoker.repository.IGameStateRepository;
import com.korobov.onehandpoker.service.IUserService;
import com.korobov.onehandpoker.utilities.ErrorResult;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameHandler implements IGameHandler {

    private final IGameEngine gameEngine;
    private final IGameStateRepository gameStateRepository;
    private final IUserService userService;

    public GameHandler(
        IGameEngine gameEngine,
        IGameStateRepository gameStateRepository,
        IUserService userService
    ) {

        this.gameEngine = gameEngine;
        this.gameStateRepository = gameStateRepository;
        this.userService = userService;
    }

    @Override
    public Result<IGameStateModel, IError> play(Long playerId, BigDecimal playerBet) {

        var playerError = verifyPlayer(playerId);

        if (playerError.isFailure()) {

            return Result.failure(playerError);
        }

        var playedGame = gameEngine.play(playerId, playerBet);

        if (playedGame.isFailure()) {

            return Result.failure(playedGame);
        }

        return gameStateRepository.save(playedGame.getSuccessData());
    }

    @Override
    public Result<IGameStateModel, IError> getGame(Long id) {

        return gameStateRepository.findById(id);
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> getGames() {

        return gameStateRepository.findAll();
    }

    @Override
    public Result<CasinoStats, IError> getStats() {

        return gameStateRepository.summarize();
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> getPlayerGames(Long id) {

        var playerError = verifyPlayer(id);

        if (playerError.isFailure()) {

            return Result.failure(playerError);
        }

        return gameStateRepository.findAllByPlayerId(id);
    }

    private ErrorResult<IError> verifyPlayer(Long playerId) {

        var player = userService.exists(playerId);

        if (player.isFailure()) {

            return ErrorResult.failure(player.getFailureData());
        }

        if (!player.getSuccessData()) {

            return ErrorResult.failure(EHandlerError.PLAYER_NOT_FOUND);
        }

        return ErrorResult.success();
    }
}
