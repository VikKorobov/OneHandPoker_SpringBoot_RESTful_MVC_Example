package com.korobov.onehandpoker.engine;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.korobov.onehandpoker.factory.IGameStateFactory;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameEngineTests {

    private static final String CASES = "com.korobov.onehandpoker.engine.GameEngineTestCases#";
    private static final Long PLAYER_ID = 1L;
    private static final BigDecimal PLAYER_BET = new BigDecimal("10.00");

    @Mock private IGameStateFactory gameStateFactory;
    @Mock private IGameStateModel gameState;

    @Captor private ArgumentCaptor<Iterable<CardRecord>> playerCardsCaptor;
    @Captor private ArgumentCaptor<EHandRank> handRankCaptor;
    @Captor private ArgumentCaptor<BigDecimal> payoutMultiplierCaptor;

    @InjectMocks
    private GameEngine gameEngine;

    @Test
    void play_whenFactoryReturnsSuccess_thenReturnsThatGameAndSuppliesTheDealtHand() {

        when(gameStateFactory.create(any(), any(), any(), any(), any()))
            .thenReturn(Result.success(gameState));

        var result = gameEngine.play(PLAYER_ID, PLAYER_BET);

        assertTrue(result.isSuccess());
        assertSame(gameState, result.getSuccessData());

        verify(gameStateFactory, times(1)).create(
            eq(PLAYER_ID),
            eq(PLAYER_BET),
            playerCardsCaptor.capture(),
            handRankCaptor.capture(),
            payoutMultiplierCaptor.capture()
        );

        var playerCards = StreamSupport
            .stream(playerCardsCaptor.getValue().spliterator(), false)
            .toList();

        assertEquals(5, playerCards.size());
        assertEquals(5, new HashSet<>(playerCards).size());
        assertTrue(playerCards.stream().allMatch(card -> card != null));

        var handRank = handRankCaptor.getValue();
        var payoutMultiplier = payoutMultiplierCaptor.getValue();

        assertNotNull(handRank);
        assertNotNull(payoutMultiplier);
        assertEquals(0, multiplierFor(handRank).compareTo(payoutMultiplier));
        verifyNoMoreInteractions(gameStateFactory);
    }

    @ParameterizedTest
    @MethodSource(CASES + "propagatedFailures")
    void play_whenFactoryReturnsFailure_thenReturnsThatFailure(IError expectedError) {

        when(gameStateFactory.create(any(), any(), any(), any(), any()))
            .thenReturn(Result.failure(expectedError));

        var result = gameEngine.play(PLAYER_ID, PLAYER_BET);

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage());

        verify(gameStateFactory, times(1)).create(
            eq(PLAYER_ID),
            eq(PLAYER_BET),
            any(),
            any(),
            any()
        );
        verifyNoMoreInteractions(gameStateFactory);
    }

    private static BigDecimal multiplierFor(EHandRank handRank) {

        var multiplier = switch (handRank) {
            case ROYAL_FLUSH -> "4000";
            case STRAIGHT_FLUSH -> "500";
            case FOUR_OF_A_KIND -> "150";
            case FULL_HOUSE -> "40";
            case FLUSH -> "20";
            case STRAIGHT -> "12";
            case THREE_OF_A_KIND -> "7";
            case TWO_PAIR -> "3.5";
            case JACKS_OR_BETTER -> "1.5";
            case LOW_PAIR -> "1";
            case HIGH_CARD -> "0";
        };

        return new BigDecimal(multiplier);
    }
}
