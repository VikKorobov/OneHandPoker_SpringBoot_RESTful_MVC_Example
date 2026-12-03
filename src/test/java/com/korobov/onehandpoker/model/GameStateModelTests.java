package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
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
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.gameState;

class GameStateModelTests {

    private static Stream<Long> invalidPlayerIds() {

        return Stream.of(null, 0L, -1L, Long.MIN_VALUE);
    }

    private static Stream<BigDecimal> invalidPlayerBets() {

        return decimals(null, "0", "0.00", "-0.01", "-1.00", "-999999999999999999999999.99", "1.999");
    }

    private static Stream<BigDecimal> invalidWinMultipliers() {

        return decimals(null, "-0.01", "-1.00", "-999999999999999999999999.99");
    }

    private static Stream<Arguments> invalidPlayerCards() {

        return Stream.of(
            Arguments.of((Object) null),
            Arguments.of((Object) new CardRecord[0]),
            Arguments.of((Object) new CardRecord[5]),
            Arguments.of((Object) hand("TH JH QH KH null")),
            Arguments.of((Object) hand("null JH QH KH")),
            Arguments.of((Object) hand("TH JH QH null AH AS"))
        );
    }

    private static Stream<Long> validPlayerIds() {

        return Stream.of(1L, 100L, Long.MAX_VALUE);
    }

    private static Stream<Arguments> validPlayerCards() {

        return Stream.of(
            Arguments.of((Object) hand("TH JH QH KH AH")),
            Arguments.of((Object) hand("TS JS QS KS AS"))
        );
    }

    private static Stream<BigDecimal> validPlayerBets() {

        return decimals("0.01", "1", "1.00", "10.50", "999999999999999999999999.99");
    }

    private static Stream<BigDecimal> validWinMultipliers() {

        return decimals("0", "0.00", "0.01", "0.5", "1", "1.00", "1.50", "2.555", "250.00", "999999999999999999999999.99");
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
            Arguments.of(decimal("999999999999999999999999.99"), decimal("2"), decimal("1999999999999999999999999.98"))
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
            Arguments.of(decimal("999999999999999999999999.99"), decimal("2"), decimal("999999999999999999999999.99"))
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPlayerIds")
    void create_givenOtherwiseValidInput_whenPlayerIdIsInvalid_thenReturnsFailureWithInvalidPlayerIdError(
        Long invalidPlayerId
    ) {

    }

    @ParameterizedTest
    @MethodSource("invalidPlayerCards")
    void create_givenOtherwiseValidInput_whenPlayerCardsAreInvalid_thenReturnsFailureWithInvalidPlayerCardsError(
        CardRecord[] invalidPlayerCards
    ) {

    }

    @ParameterizedTest
    @MethodSource("invalidPlayerBets")
    void create_givenOtherwiseValidInput_whenPlayerBetIsInvalid_thenReturnsFailureWithInvalidPlayerBetError(
        BigDecimal invalidPlayerBet
    ) {

    }

    @ParameterizedTest
    @MethodSource("invalidWinMultipliers")
    void create_givenOtherwiseValidInput_whenWinMultiplierIsInvalid_thenReturnsFailureWithInvalidWinMultiplierError(
        BigDecimal invalidWinMultiplier
    ) {

    }

    @Test
    void create_givenOtherwiseValidInput_whenHandRankIsNull_thenReturnsFailureWithInvalidHandRankError() {

    }

    @ParameterizedTest
    @MethodSource("validPlayerIds")
    void create_givenOtherwiseValidInput_whenPlayerIdIsValid_thenReturnsSuccessResult(Long validPlayerId) {

    }

    @ParameterizedTest
    @MethodSource("validPlayerCards")
    void create_givenOtherwiseValidInput_whenPlayerCardsAreValid_thenReturnsSuccessResult(CardRecord[] validPlayerCards) {

    }

    @ParameterizedTest
    @EnumSource(EHandRank.class)
    void create_givenOtherwiseValidInput_whenHandRankIsValid_thenReturnsSuccessResult(EHandRank validHandRank) {

    }

    @ParameterizedTest
    @MethodSource("validPlayerBets")
    void create_givenOtherwiseValidInput_whenPlayerBetIsValid_thenReturnsSuccessResult(BigDecimal validPlayerBet) {

    }

    @ParameterizedTest
    @MethodSource("validWinMultipliers")
    void create_givenOtherwiseValidInput_whenWinMultiplierIsValid_thenReturnsSuccessResult(BigDecimal validWinMultiplier) {

    }

    @ParameterizedTest
    @MethodSource("validPlayerPayouts")
    void create_givenOtherwiseValidInput_whenPlayerPayoutIsValid_thenReturnsSuccessResult(BigDecimal validPlayerPayout) {

    }

    @ParameterizedTest
    @MethodSource("validPlayerPayouts")
    void getPlayerPayout_givenValidGameState_whenInvoked_thenReturnsExpectedPlayerPayout(
        BigDecimal validPlayerBet,
        BigDecimal validWinMultiplier,
        BigDecimal expectedPlayerPayout
    ) {

    }

    @ParameterizedTest
    @MethodSource("validPlayerNetProfits")
    void getPlayerNetProfit_givenValidGameState_whenInvoked_thenReturnsExpectedPlayerNetProfit(
        BigDecimal validPlayerBet,
        BigDecimal validWinMultiplier,
        BigDecimal expectedPlayerNetProfit
    ) {

    }
}