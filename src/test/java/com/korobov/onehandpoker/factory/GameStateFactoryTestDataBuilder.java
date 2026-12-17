package com.korobov.onehandpoker.factory;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimal;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;

class GameStateFactoryTestDataBuilder {

    private final Long VALID_PLAYER_ID = 1L;
    private final Iterable<CardRecord> VALID_PLAYER_CARDS = hand("TH JH QH KH AH");
    private final EHandRank VALID_HAND_RANK = EHandRank.ROYAL_FLUSH;
    private final BigDecimal VALID_PLAYER_BET = decimal("10.00");
    private final BigDecimal VALID_PAYOUT_MULTIPLIER = decimal("250");

    private Long PlayerId = VALID_PLAYER_ID;
    private Iterable<CardRecord> PlayerCards = VALID_PLAYER_CARDS;
    private EHandRank HandRank = VALID_HAND_RANK;
    private BigDecimal PlayerBet = VALID_PLAYER_BET;
    private BigDecimal PayoutMultiplier = VALID_PAYOUT_MULTIPLIER;

    GameStateFactoryTestDataBuilder withPlayerId(Long testPlayerId) {

        this.PlayerId = testPlayerId;
        return this;
    }

    GameStateFactoryTestDataBuilder withPlayerCards(Iterable<CardRecord> testPlayerCards) {

        this.PlayerCards = testPlayerCards;
        return this;
    }

    GameStateFactoryTestDataBuilder withHandRank(EHandRank testHandRank) {

        this.HandRank = testHandRank;
        return this;
    }

    GameStateFactoryTestDataBuilder withPlayerBet(BigDecimal testPlayerBet) {

        this.PlayerBet = testPlayerBet;
        return this;
    }

    GameStateFactoryTestDataBuilder withPayoutMultiplier(BigDecimal testPayoutMultiplier) {

        this.PayoutMultiplier = testPayoutMultiplier;
        return this;
    }

    GameStateFactoryTestData build() {

        return new GameStateFactoryTestData(
            PlayerId,
            PlayerCards,
            HandRank,
            PlayerBet,
            PayoutMultiplier
        );
    }
}
