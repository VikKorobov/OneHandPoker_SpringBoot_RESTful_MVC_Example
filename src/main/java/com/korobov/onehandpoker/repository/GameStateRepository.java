package com.korobov.onehandpoker.repository;

import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameStateRepository implements IGameStateRepository {

    public GameStateRepository(IGameStateJPARepository jpaRepository) {

    }

    @Override
    public Result<IGameStateModel, IError> save(IGameStateModel model) {

        throw new UnsupportedOperationException("Unimplemented method 'save'");
    }

    @Override
    public Result<IGameStateModel, IError> findById(Long id) {

        throw new UnsupportedOperationException("Unimplemented method 'findById'");
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> findAll() {

        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public Result<Iterable<IGameStateModel>, IError> findAllByPlayerId(Long playerId) {

        throw new UnsupportedOperationException("Unimplemented method 'findAllByPlayerId'");
    }
}
