package com.korobov.onehandpoker.service;

import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.korobov.onehandpoker.utilities.IError;

class UserServiceTestCases {

    static Stream<Arguments> verificationFailures() {

        return Stream.of(
            failure(new ResourceAccessException("user service unavailable"), EServiceError.VERIFICATION_FAILED),
            failure(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR), EServiceError.VERIFICATION_FAILED)
        );
    }

    private static Arguments failure(RuntimeException clientFailure, IError expectedError) {

        return Arguments.of(clientFailure, expectedError);
    }
}
