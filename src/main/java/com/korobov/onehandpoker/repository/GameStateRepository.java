package com.korobov.onehandpoker.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;

import com.korobov.onehandpoker.model.GameStateModel;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameStateRepository implements IGameStateRepository {

    private final IGameStateJPARepository jpaRepository;

    public GameStateRepository(IGameStateJPARepository jpaRepository) {

        this.jpaRepository = jpaRepository;
    }

    @Override
    public Result<IGameStateModel, IError> save(IGameStateModel model) {

        try {

            return Result.success(jpaRepository.save((GameStateModel) model));
        }
        catch (DataAccessException exception) {

            return Result.failure(ERepositoryError.PERSISTENCE_FAILED);
        }
    }

    @Override
    public Result<IGameStateModel, IError> findById(Long id) {

        try {

            return jpaRepository.findById(id)
                .map(Result::<IGameStateModel, IError>success)
                .orElseGet(() -> Result.failure(ERepositoryError.GAME_NOT_FOUND));
        }
        catch (DataAccessException exception) {

            return Result.failure(ERepositoryError.RETRIEVAL_FAILED);
        }
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> findAll() {

        try {

            return Result.success(List.copyOf(jpaRepository.findAll()));
        }
        catch (DataAccessException exception) {

            return Result.failure(ERepositoryError.RETRIEVAL_FAILED);
        }
    }

    @Override
    public Result<CasinoStats, IError> summarize() {

        try {

            var projection = jpaRepository.summarize();
            var grossProfit = projection.getGrossProfit() == null ? BigDecimal.ZERO : projection.getGrossProfit();
            var grossLoss = projection.getGrossLoss() == null ? BigDecimal.ZERO : projection.getGrossLoss();

            return Result.success(new CasinoStats(
                Math.toIntExact(projection.getGameCount()),
                Math.toIntExact(projection.getPlayerCount()),
                Math.toIntExact(projection.getWinCount()),
                Math.toIntExact(projection.getLossCount()),
                Math.toIntExact(projection.getBreakEvenCount()),
                grossProfit,
                grossLoss,
                grossProfit.subtract(grossLoss)
            ));
        }
        catch (DataAccessException exception) {

            return Result.failure(ERepositoryError.RETRIEVAL_FAILED);
        }
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> findAllByPlayerId(Long playerId) {

        try {

            List<IGameStateModel> games = new ArrayList<>();

            for (GameStateModel game : jpaRepository.findAll()) {

                if (playerId.equals(game.getPlayerId())) {

                    games.add(game);
                }
            }

            return Result.success(List.copyOf(games));
        }
        catch (DataAccessException exception) {

            return Result.failure(ERepositoryError.RETRIEVAL_FAILED);
        }
    }
}
