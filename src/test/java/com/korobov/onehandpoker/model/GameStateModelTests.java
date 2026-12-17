package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStateModelTests {

    private static final String CASES = "com.korobov.onehandpoker.model.GameStateModelTestCases#";

    private final GameStateModelTestDataBuilder testDataBuilder = new GameStateModelTestDataBuilder();

    @ParameterizedTest
    @MethodSource(CASES + "invalidPlayerIds")
    void create_givenOtherwiseValidInput_whenPlayerIdIsInvalid_thenReturnsFailureWithInvalidPlayerIdError(Long invalidPlayerId) {

        var testData = testDataBuilder
            .withPlayerId(invalidPlayerId)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isFailure());
        assertEquals(EModelError.INVALID_PLAYER_ID, result.getFailureData());
    }

    @ParameterizedTest
    @MethodSource(CASES + "invalidPlayerCards")
    void create_givenOtherwiseValidInput_whenPlayerCardsAreInvalid_thenReturnsFailureWithInvalidPlayerCardsError(Iterable<CardRecord> invalidPlayerCards) {
        
        var testData = testDataBuilder
            .withPlayerCards(invalidPlayerCards)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isFailure());
        assertEquals(EModelError.INVALID_PLAYER_CARDS, result.getFailureData());
    }

    @ParameterizedTest
    @MethodSource(CASES + "invalidPlayerBets")
    void create_givenOtherwiseValidInput_whenPlayerBetIsInvalid_thenReturnsFailureWithInvalidPlayerBetError(BigDecimal invalidPlayerBet) {

        var testData = testDataBuilder
            .withPlayerBet(invalidPlayerBet)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isFailure());
        assertEquals(EModelError.INVALID_PLAYER_BET, result.getFailureData());
    }

    @ParameterizedTest
    @MethodSource(CASES + "invalidPayoutMultipliers")
    void create_givenOtherwiseValidInput_whenPayoutMultiplierIsInvalid_thenReturnsFailureWithInvalidPayoutMultiplierError(BigDecimal invalidPayoutMultiplier) {

        var testData = testDataBuilder
            .withPayoutMultiplier(invalidPayoutMultiplier)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isFailure());
        assertEquals(EModelError.INVALID_PAYOUT_MULTIPLIER, result.getFailureData());
    }

    @Test
    void create_givenOtherwiseValidInput_whenHandRankIsNull_thenReturnsFailureWithInvalidHandRankError() {

        var testData = testDataBuilder
            .withHandRank(null)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isFailure());
        assertEquals(EModelError.INVALID_HAND_RANK, result.getFailureData());
    }

    @Test
    void create_givenMutablePlayerCards_whenOriginalCardsAreModified_thenGameStateRemainsUnchanged() {

        var originalCards = new ArrayList<CardRecord>();
        hand("TH JH QH KH AH").forEach(originalCards::add);

        var testData = testDataBuilder
            .withPlayerCards(originalCards)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());

        var gameState = result.getSuccessData();

        originalCards.clear();

        assertIterableEquals(
            hand("TH JH QH KH AH"),
            gameState.getPlayerCards()
        );
    }

    @ParameterizedTest
    @MethodSource(CASES + "validPlayerIds")
    void create_givenOtherwiseValidInput_whenPlayerIdIsValid_thenReturnsSuccessResult(Long validPlayerId) {

        var testData = testDataBuilder
            .withPlayerId(validPlayerId)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());
    }

    @ParameterizedTest
    @MethodSource(CASES + "validPlayerCards")
    void create_givenOtherwiseValidInput_whenPlayerCardsAreValid_thenReturnsSuccessResult(Iterable<CardRecord> validPlayerCards) {

        var testData = testDataBuilder
            .withPlayerCards(validPlayerCards)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());
    }

    @ParameterizedTest
    @EnumSource(EHandRank.class)
    void create_givenOtherwiseValidInput_whenHandRankIsValid_thenReturnsSuccessResult(EHandRank validHandRank) {

        var testData = testDataBuilder
            .withHandRank(validHandRank)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());
    }

    @ParameterizedTest
    @MethodSource(CASES + "validPlayerBets")
    void create_givenOtherwiseValidInput_whenPlayerBetIsValid_thenReturnsSuccessResult(BigDecimal validPlayerBet) {

        var testData = testDataBuilder
            .withPlayerBet(validPlayerBet)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());
    }

    @ParameterizedTest
    @MethodSource(CASES + "validPayoutMultipliers")
    void create_givenOtherwiseValidInput_whenWinMultiplierIsValid_thenReturnsSuccessResult(BigDecimal validWinMultiplier) {

        var testData = testDataBuilder
            .withPayoutMultiplier(validWinMultiplier)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());
    }

    @ParameterizedTest
    @MethodSource(CASES + "validGameStates")
    void create_givenAllValidInput_WhenCalled_ThenReturnsSuccessResult(
        Long validPlayerId, 
        Iterable<CardRecord> validPlayerCards, 
        EHandRank validHandRank, 
        BigDecimal validPlayerBet, 
        BigDecimal validPayoutMultiplier
    ) {

        var result = GameStateModel.create(
            validPlayerId,
            validPlayerCards,
            validHandRank,
            validPlayerBet,
            validPayoutMultiplier
        );

        assertTrue(result.isSuccess());

        var gameState = result.getSuccessData();

        assertNotNull(gameState);

        assertAll(
            () -> assertEquals(validPlayerId, gameState.getPlayerId()),
            () -> assertIterableEquals(validPlayerCards, gameState.getPlayerCards()),
            () -> assertEquals(validHandRank, gameState.getHandRank()),
            () -> assertEquals(validPlayerBet.setScale(2), gameState.getPlayerBet()),
            () -> assertEquals(validPayoutMultiplier.setScale(1), gameState.getPayoutMultiplier())
        );
    }

    @ParameterizedTest
    @MethodSource(CASES + "validPlayerPayouts")
    void getPlayerPayout_givenValidGameState_whenInvoked_thenReturnsExpectedPlayerPayout(
        BigDecimal validPlayerBet,
        BigDecimal validWinMultiplier,
        BigDecimal expectedPlayerPayout
    ) {

        var testData = testDataBuilder
            .withPlayerBet(validPlayerBet)
            .withPayoutMultiplier(validWinMultiplier)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());

        var gameState = result.getSuccessData();

        assertEquals(expectedPlayerPayout, gameState.getPlayerPayout());
    }

    @ParameterizedTest
    @MethodSource(CASES + "validPlayerNetProfits")
    void getPlayerNetProfit_givenValidGameState_whenInvoked_thenReturnsExpectedPlayerNetProfit(
        BigDecimal validPlayerBet,
        BigDecimal validWinMultiplier,
        BigDecimal expectedPlayerNetProfit
    ) {
        var testData = testDataBuilder
            .withPlayerBet(validPlayerBet)
            .withPayoutMultiplier(validWinMultiplier)
            .build();

        var result = GameStateModel.create(
            testData.playerId(),
            testData.playerCards(),
            testData.handRank(),
            testData.playerBet(),
            testData.payoutMultiplier()
        );

        assertTrue(result.isSuccess());

        var gameState = result.getSuccessData();

        assertEquals(expectedPlayerNetProfit, gameState.getPlayerNetProfit());
    }
}