package com.korobov.onehandpoker.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.korobov.onehandpoker.model.GameStateModel;
import com.korobov.onehandpoker.utilities.IError;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameStateRepositoryTests {

    private static final String CASES = "com.korobov.onehandpoker.repository.GameStateRepositoryTestCases#";
    private static final Long STORED_GAME_ID = 5L;
    private static final Long MISSING_GAME_ID = 99L;
    private static final Long SOME_PLAYER_ID = 1L;
    private static final Long OTHER_PLAYER_ID = 2L;

    @Mock private IGameStateJPARepository jpaRepository;
    @Mock private GameStateModel gameState;
    @Mock private GameStateModel otherPlayersGame;
    @Mock private CasinoStatsProjection casinoStatsProjection;

    @InjectMocks
    private GameStateRepository gameStateRepository;

    @Test
    void save_whenJpaSaveSucceeds_thenReturnsSuccessResultWithPersistedGame() {

        when(jpaRepository.save(gameState)).thenReturn(gameState);

        var result = gameStateRepository.save(gameState);

        assertTrue(result.isSuccess());
        assertSame(gameState, result.getSuccessData());
        verify(jpaRepository, times(1)).save(gameState);
        verifyNoMoreInteractions(jpaRepository);
    }

    @ParameterizedTest
    @MethodSource(CASES + "persistenceFailures")
    void save_whenJpaSaveFails_thenReturnsFailureResultWithExpectedError(
        RuntimeException jpaFailure,
        IError expectedError
    ) {

        when(jpaRepository.save(gameState)).thenThrow(jpaFailure);

        var result = gameStateRepository.save(gameState);

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage());
        verify(jpaRepository, times(1)).save(gameState);
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void findById_whenGameExists_thenReturnsSuccessResultWithGame() {

        when(jpaRepository.findById(STORED_GAME_ID)).thenReturn(Optional.of(gameState));

        var result = gameStateRepository.findById(STORED_GAME_ID);

        assertTrue(result.isSuccess());
        assertSame(gameState, result.getSuccessData());
        verify(jpaRepository, times(1)).findById(STORED_GAME_ID);
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void findById_whenGameIsMissing_thenReturnsFailureResultWithGameNotFoundError() {

        when(jpaRepository.findById(MISSING_GAME_ID)).thenReturn(Optional.empty());

        var result = gameStateRepository.findById(MISSING_GAME_ID);

        assertTrue(result.isFailure());
        assertEquals(ERepositoryError.GAME_NOT_FOUND, result.getFailureData());
        assertEquals(ERepositoryError.GAME_NOT_FOUND.getMessage(), result.getFailureData().getMessage());
        verify(jpaRepository, times(1)).findById(MISSING_GAME_ID);
        verifyNoMoreInteractions(jpaRepository);
    }

    @ParameterizedTest
    @MethodSource(CASES + "retrievalFailures")
    void findById_whenJpaRetrievalFails_thenReturnsFailureResultWithExpectedError(
        RuntimeException jpaFailure,
        IError expectedError
    ) {

        when(jpaRepository.findById(STORED_GAME_ID)).thenThrow(jpaFailure);

        var result = gameStateRepository.findById(STORED_GAME_ID);

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage());
        verify(jpaRepository, times(1)).findById(STORED_GAME_ID);
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void findAll_whenGamesExist_thenReturnsSuccessResultWithGames() {

        when(jpaRepository.findAll()).thenReturn(List.of(gameState));

        var result = gameStateRepository.findAll();

        assertTrue(result.isSuccess());
        assertIterableEquals(List.of(gameState), result.getSuccessData());
        verify(jpaRepository, times(1)).findAll();
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void findAll_whenNoGamesExist_thenReturnsSuccessResultWithEmptyCollection() {

        when(jpaRepository.findAll()).thenReturn(List.of());

        var result = gameStateRepository.findAll();

        assertTrue(result.isSuccess());
        assertIterableEquals(List.of(), result.getSuccessData());
        verify(jpaRepository, times(1)).findAll();
        verifyNoMoreInteractions(jpaRepository);
    }

    @ParameterizedTest
    @MethodSource(CASES + "retrievalFailures")
    void findAll_whenJpaRetrievalFails_thenReturnsFailureResultWithExpectedError(
        RuntimeException jpaFailure,
        IError expectedError
    ) {

        when(jpaRepository.findAll()).thenThrow(jpaFailure);

        var result = gameStateRepository.findAll();

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage());
        verify(jpaRepository, times(1)).findAll();
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void summarize_whenJpaSummarySucceeds_thenReturnsSuccessResultWithCasinoStats() {

        when(casinoStatsProjection.getGameCount()).thenReturn(2L);
        when(casinoStatsProjection.getPlayerCount()).thenReturn(1L);
        when(casinoStatsProjection.getWinCount()).thenReturn(1L);
        when(casinoStatsProjection.getLossCount()).thenReturn(1L);
        when(casinoStatsProjection.getBreakEvenCount()).thenReturn(0L);
        when(casinoStatsProjection.getGrossProfit()).thenReturn(new BigDecimal("10.00"));
        when(casinoStatsProjection.getGrossLoss()).thenReturn(new BigDecimal("4.00"));
        when(jpaRepository.summarize()).thenReturn(casinoStatsProjection);

        var result = gameStateRepository.summarize();

        assertTrue(result.isSuccess());
        assertEquals(
            new CasinoStats(2, 1, 1, 1, 0, new BigDecimal("10.00"), new BigDecimal("4.00"), new BigDecimal("6.00")),
            result.getSuccessData()
        );
        verify(jpaRepository, times(1)).summarize();
        verifyNoMoreInteractions(jpaRepository);
    }

    @ParameterizedTest
    @MethodSource(CASES + "retrievalFailures")
    void summarize_whenJpaRetrievalFails_thenReturnsFailureResultWithExpectedError(
        RuntimeException jpaFailure,
        IError expectedError
    ) {

        when(jpaRepository.summarize()).thenThrow(jpaFailure);

        var result = gameStateRepository.summarize();

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        verify(jpaRepository, times(1)).summarize();
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void findAllByPlayerId_whenStoredGamesIncludeThatPlayer_thenReturnsSuccessResultWithThoseGames() {

        when(gameState.getPlayerId()).thenReturn(SOME_PLAYER_ID);
        when(otherPlayersGame.getPlayerId()).thenReturn(OTHER_PLAYER_ID);
        when(jpaRepository.findAll()).thenReturn(List.of(gameState, otherPlayersGame));

        var result = gameStateRepository.findAllByPlayerId(SOME_PLAYER_ID);

        assertTrue(result.isSuccess());
        assertIterableEquals(List.of(gameState), result.getSuccessData());
        verify(jpaRepository, times(1)).findAll();
        verify(gameState, times(1)).getPlayerId();
        verify(otherPlayersGame, times(1)).getPlayerId();
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void findAllByPlayerId_whenNoStoredGameBelongsToThatPlayer_thenReturnsSuccessResultWithEmptyCollection() {

        when(otherPlayersGame.getPlayerId()).thenReturn(OTHER_PLAYER_ID);
        when(jpaRepository.findAll()).thenReturn(List.of(otherPlayersGame));

        var result = gameStateRepository.findAllByPlayerId(SOME_PLAYER_ID);

        assertTrue(result.isSuccess());
        assertIterableEquals(List.of(), result.getSuccessData());
        verify(jpaRepository, times(1)).findAll();
        verify(otherPlayersGame, times(1)).getPlayerId();
        verifyNoMoreInteractions(jpaRepository);
    }

    @ParameterizedTest
    @MethodSource(CASES + "retrievalFailures")
    void findAllByPlayerId_whenJpaRetrievalFails_thenReturnsFailureResultWithExpectedError(
        RuntimeException jpaFailure,
        IError expectedError
    ) {

        when(jpaRepository.findAll()).thenThrow(jpaFailure);

        var result = gameStateRepository.findAllByPlayerId(SOME_PLAYER_ID);

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage());
        verify(jpaRepository, times(1)).findAll();
        verifyNoMoreInteractions(jpaRepository);
    }
}
