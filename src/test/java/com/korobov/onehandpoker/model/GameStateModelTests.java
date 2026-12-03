package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimal;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimals;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.gameState;

class GameStateModelTests {

    private final GameStateModelTestDataBuilder testDataBuilder = new GameStateModelTestDataBuilder();

    private static Stream<Long> invalidPlayerIds() {

        return Stream.of(null, 0L, -1L, Long.MIN_VALUE);
    }

    private static Stream<BigDecimal> invalidPlayerBets() {

        return decimals(null, "0", "0.00", "-0.01", "-1.00", "-999999999999999999999999.99", "1.999");
    }

    private static Stream<BigDecimal> invalidPayoutMultipliers() {

        return decimals(null, "-0.01", "-1.00", "-999999999999999999999999.99");
    }

    private static Stream<Iterable<CardRecord>> invalidPlayerCards() {

        return Stream.of(
            null,
            Arrays.asList(new CardRecord[5]),
            hand("TH JH QH KH null"),
            hand("null JH QH KH"),
            hand("TH JH QH null AH AS")
        );
    }

    private static Stream<Long> validPlayerIds() {

        return Stream.of(1L, 100L, Long.MAX_VALUE);
    }

    private static Stream<Iterable<CardRecord>> validPlayerCards() {

        return Stream.of(
            hand("TH JH QH KH AH"),
            hand("TS JS QS KS AS"),
            hand("TH"),
            hand("TH JH"),
            hand("TH TH JH QH KH"),
            hand("TH JH QH KH AH AS")
        );
    }

    private static Stream<BigDecimal> validPlayerBets() {

        return decimals("0.01", "1", "1.00", "10.50", "999999999999999999999999.99");
    }

    private static Stream<BigDecimal> validPayoutMultipliers() {

        return decimals("0", "0.00", "0.1", "0.5", "1", "1.00", "1.50", "2.5", "250.00", "999999999999999999999999.9");
    }

    private static Stream<Arguments> validGameStates() {

        return Stream.of(
            gameState(1L, "TH JH QH KH AH", EHandRank.ROYAL_FLUSH, "10.00", "250"),
            gameState(2L, "9H 9S 9C 9D 2H", EHandRank.FOUR_OF_A_KIND, "20.00", "50"),
            gameState(3L, "QH QS QC 7D 7H", EHandRank.FULL_HOUSE, "15.00", "9")
        );
    }

    private static Stream<Arguments> validPlayerPayouts() {

        return Stream.of(
            Arguments.of(decimal("10.00"), decimal("0"), decimal("0.00")),
            Arguments.of(decimal("10.00"), decimal("0.5"), decimal("5.00")),
            Arguments.of(decimal("10.00"), decimal("1"), decimal("10.00")),
            Arguments.of(decimal("10.00"), decimal("2"), decimal("20.00")),
            Arguments.of(decimal("10.50"), decimal("1.5"), decimal("15.75")),
            Arguments.of(decimal("0.01"), decimal("1"), decimal("0.01")),
            Arguments.of(decimal("0.01"), decimal("2"), decimal("0.02")),
            Arguments.of(decimal("10.00"), decimal("250"), decimal("2500.00")),
            Arguments.of(decimal("10.00"), decimal("2.00"), decimal("20.00")),
            Arguments.of(decimal("999999999999999999999999.99"), decimal("2"), decimal("1999999999999999999999999.98")),
            Arguments.of(decimal("0.01"), decimal("0.5"), decimal("0.00")),
            Arguments.of(decimal("0.01"), decimal("1.9"), decimal("0.01")),
            Arguments.of(decimal("10.01"), decimal("1.5"), decimal("15.01"))
        );
    }

    private static Stream<Arguments> validPlayerNetProfits() {

        return Stream.of(
            Arguments.of(decimal("10.00"), decimal("0"), decimal("-10.00")),
            Arguments.of(decimal("10.00"), decimal("0.5"), decimal("-5.00")),
            Arguments.of(decimal("10.00"), decimal("1"), decimal("0.00")),
            Arguments.of(decimal("10.00"), decimal("1.5"), decimal("5.00")),
            Arguments.of(decimal("10.00"), decimal("2"), decimal("10.00")),
            Arguments.of(decimal("10.50"), decimal("1.5"), decimal("5.25")),
            Arguments.of(decimal("0.01"), decimal("0"), decimal("-0.01")),
            Arguments.of(decimal("0.01"), decimal("1"), decimal("0.00")),
            Arguments.of(decimal("0.01"), decimal("2"), decimal("0.01")),
            Arguments.of(decimal("10.00"), decimal("250"), decimal("2490.00")),
            Arguments.of(decimal("10.00"), decimal("2.00"), decimal("10.00")),
            Arguments.of(decimal("999999999999999999999999.99"), decimal("0"), decimal("-999999999999999999999999.99")),
            Arguments.of(decimal("999999999999999999999999.99"), decimal("2"), decimal("999999999999999999999999.99")),
            Arguments.of(decimal("0.01"), decimal("0.5"), decimal("-0.01")),
            Arguments.of(decimal("0.01"), decimal("1.9"), decimal("0.00")),
            Arguments.of(decimal("10.01"), decimal("1.5"), decimal("5.00"))
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPlayerIds")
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
    @MethodSource("invalidPlayerCards")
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
    @MethodSource("invalidPlayerBets")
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
    @MethodSource("invalidPayoutMultipliers")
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
    @MethodSource("validPlayerIds")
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
    @MethodSource("validPlayerCards")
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
    @MethodSource("validPlayerBets")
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
    @MethodSource("validPayoutMultipliers")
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
    @MethodSource("validGameStates")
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
    @MethodSource("validPlayerPayouts")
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
    @MethodSource("validPlayerNetProfits")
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