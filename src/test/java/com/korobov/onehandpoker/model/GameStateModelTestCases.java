package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimal;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimals;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.gameState;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;

class GameStateModelTestCases {

    static Stream<Long> invalidPlayerIds() {

        return Stream.of(null, 0L, -1L, Long.MIN_VALUE);
    }

    static Stream<BigDecimal> invalidPlayerBets() {

        return decimals(null, "0", "0.00", "-0.01", "-1.00", "-999999999999999999999999.99", "1.999");
    }

    static Stream<BigDecimal> invalidPayoutMultipliers() {

        return decimals(null, "-0.01", "-1.00", "-999999999999999999999999.99");
    }

    static Stream<Iterable<CardRecord>> invalidPlayerCards() {

        return Stream.of(
            null,
            Arrays.asList(new CardRecord[5]),
            hand("TH JH QH KH null"),
            hand("null JH QH KH"),
            hand("TH JH QH null AH AS")
        );
    }

    static Stream<Long> validPlayerIds() {

        return Stream.of(1L, 100L, Long.MAX_VALUE);
    }

    static Stream<Iterable<CardRecord>> validPlayerCards() {

        return Stream.of(
            hand("TH JH QH KH AH"),
            hand("TS JS QS KS AS"),
            hand("TD JD QD KD AD"),
            hand("TC JC QC KC AC")
        );
    }

    static Stream<BigDecimal> validPlayerBets() {

        return decimals("0.01", "1", "1.00", "10.50", "999999999999999999999999.99");
    }

    static Stream<BigDecimal> validPayoutMultipliers() {

        return decimals("0", "0.00", "0.1", "0.5", "1", "1.00", "1.50", "2.5", "250.00", "999999999999999999999999.9");
    }

    static Stream<Arguments> matchingHands() {

        return Stream.of(
            rankedHand("TH JH QH KH AH", EHandRank.ROYAL_FLUSH),
            rankedHand("9H TH JH QH KH", EHandRank.STRAIGHT_FLUSH),
            rankedHand("AH 2H 3H 4H 5H", EHandRank.STRAIGHT_FLUSH),
            rankedHand("9H 9S 9C 9D 2H", EHandRank.FOUR_OF_A_KIND),
            rankedHand("QH QS QC 7D 7H", EHandRank.FULL_HOUSE),
            rankedHand("2H 5H 7H 9H KH", EHandRank.FLUSH),
            rankedHand("AH 3H 5H 7H 9H", EHandRank.FLUSH),
            rankedHand("9H TH JC QS KD", EHandRank.STRAIGHT),
            rankedHand("TH JH QC KS AD", EHandRank.STRAIGHT),
            rankedHand("AH 2D 3C 4S 5H", EHandRank.STRAIGHT),
            rankedHand("9H 9S 9C 2D 3H", EHandRank.THREE_OF_A_KIND),
            rankedHand("KH KD QH QD 2C", EHandRank.TWO_PAIR),
            rankedHand("JH JD TH TD 6H", EHandRank.TWO_PAIR),
            rankedHand("JH JD 3C 4S 6H", EHandRank.JACKS_OR_BETTER),
            rankedHand("AH AD 3C 5S 7H", EHandRank.JACKS_OR_BETTER),
            rankedHand("TH TD 3C 4S 6H", EHandRank.LOW_PAIR),
            rankedHand("2H 2D 4C 6S 8H", EHandRank.LOW_PAIR),
            rankedHand("2H 5D 7C 9S KH", EHandRank.HIGH_CARD),
            rankedHand("AH 2D 3C 4S 6H", EHandRank.HIGH_CARD),
            rankedHand("KH AD 2C 3S 4H", EHandRank.HIGH_CARD)
        );
    }

    static Stream<Arguments> validGameStates() {

        return Stream.of(
            gameState(1L, "TH JH QH KH AH", EHandRank.ROYAL_FLUSH, "10.00", "250"),
            gameState(2L, "9H 9S 9C 9D 2H", EHandRank.FOUR_OF_A_KIND, "20.00", "50"),
            gameState(3L, "QH QS QC 7D 7H", EHandRank.FULL_HOUSE, "15.00", "9")
        );
    }

    static Stream<Arguments> validPlayerPayouts() {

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

    static Stream<Arguments> validPlayerNetProfits() {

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

    private static Arguments rankedHand(String notation, EHandRank handRank) {

        return Arguments.of(hand(notation), handRank);
    }
}
