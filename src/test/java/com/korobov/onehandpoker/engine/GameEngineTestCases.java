package com.korobov.onehandpoker.engine;

import java.util.stream.Stream;

import com.korobov.onehandpoker.model.EModelError;
import com.korobov.onehandpoker.utilities.IError;

final class GameEngineTestCases {

    private GameEngineTestCases() {

    }

    static Stream<IError> propagatedFailures() {

        return Stream.of(
            EModelError.INVALID_PLAYER_ID,
            EModelError.INVALID_PLAYER_BET
        );
    }
}
