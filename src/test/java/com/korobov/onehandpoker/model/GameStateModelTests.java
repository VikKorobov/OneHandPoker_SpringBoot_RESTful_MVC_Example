package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimals;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.winnings;

class GameStateModelTests {

    private static Stream<Long> invalidPlayerIds() {

        return Stream.of(null, 0L, -1L, Long.MIN_VALUE);
    }

    private static Stream<EHandRank> invalidHandRanks() {

        return Stream.of((EHandRank) null);
    }

    private static Stream<BigDecimal> invalidPlayerBets() {

        return decimals(null, "0", "0.00", "-0.01", "-1.00", "-999999999999999999999999.99", "1.999");
    }

    private static Stream<BigDecimal> invalidWinMultipliers() {

        return decimals(null, "-0.01", "-1.00", "-999999999999999999999999.99");
    }

    private static Stream<BigDecimal> invalidPlayerPayouts() {

        return decimals(null, "-0.01", "-1.00", "-999999999999999999999999.99", "1.999");
    }

    private static Stream<Arguments> invalidPlayerCards() {

        return Stream.of(
            Arguments.of((Object) null),
            Arguments.of((Object) new CardRecord[0]),
            Arguments.of((Object) new CardRecord[5]),
            Arguments.of((Object) hand("TH JH QH KH null")),
            Arguments.of((Object) hand("TH JH QH KH")),
            Arguments.of((Object) hand("TH JH QH KH AH AS"))
        );
    }

    private static Stream<Arguments> duplicatePlayerCards() {

        return Stream.of(
            Arguments.of((Object) hand("TH JH QH KH KH")),
            Arguments.of((Object) hand("TH TH QH KH KH")),
            Arguments.of((Object) hand("AH AH AH AH AH"))
        );
    }


    private static Stream<Arguments> inconsistentHandRanks() {

        return Stream.of(
            Arguments.of(hand("AH 2S 3C 4D 5H"), EHandRank.HIGH_CARD),
            Arguments.of(hand("TH JS QC KD AH"), EHandRank.HIGH_CARD),
            Arguments.of(hand("QH KS AC 2D 3H"), EHandRank.STRAIGHT)
        );
    }

    private static Stream<Arguments> inconsistentPlayerPayouts() {
        return Stream.of(
            winnings("10.00", "2", "19.99"),
            winnings("10.00", "2", "20.01"),
            winnings("10.00", "2", "0"),
            winnings("10.00", "0", "10.00"),
            winnings("10.50", "1.5", "15.76")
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

    private static Stream<BigDecimal> validPlayerPayouts() {

        return decimals("0", "0.00", "0.01", "1", "1.00", "10.50", "999999999999999999999999.99");
    }

    private static Stream<BigDecimal> validWinMultipliers() {

        return decimals("0", "0.00", "0.01", "0.5", "1", "1.00", "1.50", "2.555", "250.00", "999999999999999999999999.99");
    }

    private static Stream<Arguments> consistentHandRanks() {

        return Stream.of(
            Arguments.of(hand("TH JH QH KH AH"), EHandRank.ROYAL_FLUSH), // Royal flush
            Arguments.of(hand("5S 6S 7S 8S 9S"), EHandRank.STRAIGHT_FLUSH), // Straight flush
            Arguments.of(hand("AC 2C 3C 4C 5C"), EHandRank.STRAIGHT_FLUSH), // Ace-low straight flush
            Arguments.of(hand("KH KS KC KD 2H"), EHandRank.FOUR_OF_A_KIND), // Four of a kind
            Arguments.of(hand("QH QS QC 7D 7H"), EHandRank.FULL_HOUSE), // Full house
            Arguments.of(hand("2D 5D 7D JD AD"), EHandRank.FLUSH), // Flush
            Arguments.of(hand("7H 3S 5C 4D 6H"), EHandRank.STRAIGHT), // Regular straight
            Arguments.of(hand("AH 2S 3C 4D 5H"), EHandRank.STRAIGHT), // Ace-low straight
            Arguments.of(hand("TH JS QC KD AH"), EHandRank.STRAIGHT), // Ace-high straight
            Arguments.of(hand("8H 8S 8C 4D KH"), EHandRank.THREE_OF_A_KIND), // Three of a kind
            Arguments.of(hand("KH KS TC TD AH"), EHandRank.TWO_PAIR), // Two pair
            Arguments.of(hand("JH JS 3C 7D 9H"), EHandRank.JACKS_OR_BETTER), // Jacks or better - pair of jacks (lower boundary)
            Arguments.of(hand("AH AS 3C 7D 9H"), EHandRank.JACKS_OR_BETTER), // Jacks or better - pair of aces (upper boundary)
            Arguments.of(hand("2H 2S 5C 7D KH"), EHandRank.LOW_PAIR), // Low pair - pair of twos (lower boundary)
            Arguments.of(hand("TH TS 3C 7D KH"), EHandRank.LOW_PAIR), // Low pair - pair of tens (upper boundary)
            Arguments.of(hand("2H 5S 7C 9D KH"), EHandRank.HIGH_CARD), // High card
            Arguments.of(hand("QH KS AC 2D 3H"), EHandRank.HIGH_CARD) // High card - invalid wraparound straight
        );
    }

    private static Stream<Arguments> consistentPlayerPayouts() {
        
        return Stream.of(
            winnings("10.00", "0", "0"),
            winnings("10.00", "0.5", "5.00"),
            winnings("10.00", "1", "10.00"),
            winnings("10.00", "2", "20.00"),
            winnings("10.50", "1.5", "15.75"),
            winnings("100.00", "1.125", "112.50"),
            winnings("0.01", "2", "0.02"),
            winnings("10.00", "2.00", "20"),
            winnings("999999999999999999999999.99", "2", "1999999999999999999999999.98")
        );
    }
}