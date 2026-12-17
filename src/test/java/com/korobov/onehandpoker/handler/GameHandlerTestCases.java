package com.korobov.onehandpoker.handler;

import java.util.stream.Stream;

import com.korobov.onehandpoker.model.EModelError;
import com.korobov.onehandpoker.repository.ERepositoryError;
import com.korobov.onehandpoker.utilities.IError;

final class GameHandlerTestCases {

    static Stream<IError> propagatedEngineFailures() {

        return Stream.of(
            EModelError.INVALID_PLAYER_ID,
            EModelError.INVALID_PLAYER_BET
        );
    }

    static Stream<IError> propagatedGameLookupFailures() {

        return Stream.of(
            ERepositoryError.GAME_NOT_FOUND,
            ERepositoryError.RETRIEVAL_FAILED
        );
    }
}
