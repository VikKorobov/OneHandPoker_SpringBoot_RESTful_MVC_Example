package com.korobov.onehandpoker.controller;

import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;
import org.springframework.http.HttpStatus;

import com.korobov.onehandpoker.handler.EHandlerError;
import com.korobov.onehandpoker.model.EModelError;
import com.korobov.onehandpoker.repository.ERepositoryError;
import com.korobov.onehandpoker.service.EServiceError;
import com.korobov.onehandpoker.utilities.IError;

final class GameControllerTestCases {

    static Stream<Arguments> playFailures() {

        return Stream.of(
            failure(EModelError.INVALID_PLAYER_ID, HttpStatus.BAD_REQUEST),
            failure(EHandlerError.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND),
            failure(EServiceError.VERIFICATION_FAILED, HttpStatus.INTERNAL_SERVER_ERROR),
            failure(ERepositoryError.PERSISTENCE_FAILED, HttpStatus.INTERNAL_SERVER_ERROR)
        );
    }

    static Stream<Arguments> gameLookupFailures() {

        return Stream.of(
            failure(ERepositoryError.GAME_NOT_FOUND, HttpStatus.NOT_FOUND),
            failure(ERepositoryError.RETRIEVAL_FAILED, HttpStatus.INTERNAL_SERVER_ERROR)
        );
    }

    static Stream<Arguments> playerGameFailures() {

        return Stream.of(
            failure(EHandlerError.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND),
            failure(EServiceError.VERIFICATION_FAILED, HttpStatus.INTERNAL_SERVER_ERROR),
            failure(ERepositoryError.RETRIEVAL_FAILED, HttpStatus.INTERNAL_SERVER_ERROR)
        );
    }

    private static Arguments failure(IError expectedError, HttpStatus expectedStatus) {

        return Arguments.of(expectedError, expectedStatus);
    }
}
