package com.korobov.onehandpoker.factory;

import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

class GameStateFactoryTestHelper {

    private GameStateFactoryTestHelper() {

    }

    static Result<IGameStateModel, IError> create(
        GameStateFactory factory,
        GameStateFactoryTestData testData
    ) {

        return factory.create(
            testData.playerId(),
            testData.playerBet(),
            testData.playerCards(),
            testData.handRank(),
            testData.payoutMultiplier()
        );
    }
}
