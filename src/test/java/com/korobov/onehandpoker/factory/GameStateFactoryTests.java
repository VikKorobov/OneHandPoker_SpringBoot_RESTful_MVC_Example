package com.korobov.onehandpoker.factory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.utilities.IError;

import static com.korobov.onehandpoker.factory.GameStateFactoryTestHelper.create;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStateFactoryTests {

    private static final String CASES = "com.korobov.onehandpoker.factory.GameStateFactoryTestCases#";

    private final GameStateFactory factory = new GameStateFactory();
    private final GameStateFactoryTestDataBuilder testDataBuilder = new GameStateFactoryTestDataBuilder();

    @Test
    void create_givenValidInput_whenCalled_thenReturnsSuccessResultWithGameState() {

        var result = create(factory, testDataBuilder.build());

        assertTrue(result.isSuccess());

        var gameState = result.getSuccessData();

        assertNotNull(gameState);
        assertInstanceOf(IGameStateModel.class, gameState);
        assertNull(gameState.getGameId());
    }

    @ParameterizedTest
    @MethodSource(CASES + "failureCases")
    void create_givenInvalidInput_whenCalled_thenReturnsFailureResultWithExpectedError(
        GameStateFactoryTestData testData,
        IError expectedError
    ) {

        var result = create(factory, testData);

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage());
    }
}
