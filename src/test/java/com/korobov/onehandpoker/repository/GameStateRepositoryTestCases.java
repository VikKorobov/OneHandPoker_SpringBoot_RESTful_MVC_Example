package com.korobov.onehandpoker.repository;

import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;
import org.springframework.dao.DataAccessResourceFailureException;

import com.korobov.onehandpoker.utilities.IError;

class GameStateRepositoryTestCases {

    static Stream<Arguments> persistenceFailures() {

        return Stream.of(
            failure(new DataAccessResourceFailureException("database unavailable"), ERepositoryError.PERSISTENCE_FAILED)
        );
    }

    static Stream<Arguments> retrievalFailures() {

        return Stream.of(
            failure(new DataAccessResourceFailureException("database unavailable"), ERepositoryError.RETRIEVAL_FAILED)
        );
    }

    private static Arguments failure(RuntimeException jpaFailure, IError expectedError) {

        return Arguments.of(jpaFailure, expectedError);
    }
}
