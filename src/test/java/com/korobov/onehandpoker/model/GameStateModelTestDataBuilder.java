package com.korobov.onehandpoker.model;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimal;

final class GameStateModelTestDataBuilder {

    private final Long VALID_PLAYER_ID = 1L;
    private final CardRecord[] VALID_PLAYER_CARDS = hand("TH JH QH KH AH");
    private final EHandRank VALID_HAND_RANK = EHandRank.ROYAL_FLUSH;
    private final BigDecimal VALID_PLAYER_BET = decimal("10.00");
    private final BigDecimal VALID_WIN_MULTIPLIER = decimal("250");
    private final BigDecimal VALID_PLAYER_PAYOUT = decimal("2500.00");

    private Long PlayerId = VALID_PLAYER_ID;
    private CardRecord[] PlayerCards = VALID_PLAYER_CARDS;
    private EHandRank HandRank = VALID_HAND_RANK;
    private BigDecimal PlayerBet = VALID_PLAYER_BET;
    private BigDecimal WinMultiplier = VALID_WIN_MULTIPLIER;
    private BigDecimal PlayerPayout = VALID_PLAYER_PAYOUT;

    GameStateModelTestDataBuilder withPlayerId(Long testPlayerId) {

        this.PlayerId = testPlayerId;
        return this;
    }

    GameStateModelTestDataBuilder withPlayerCards(CardRecord[] testPlayerCards) {

        this.PlayerCards = testPlayerCards;
        return this;
    }

    GameStateModelTestDataBuilder withHandRank(EHandRank testHandRank) {

        this.HandRank = testHandRank;
        return this;
    }

    GameStateModelTestDataBuilder withPlayerBet(BigDecimal testPlayerBet) {

        this.PlayerBet = testPlayerBet;
        return this;
    }

    GameStateModelTestDataBuilder withWinMultiplier(BigDecimal testWinMultiplier) {

        this.WinMultiplier = testWinMultiplier;
        return this;
    }

    GameStateModelTestDataBuilder withPlayerPayout(BigDecimal testPlayerPayout) {

        this.PlayerPayout = testPlayerPayout;
        return this;
    }

    GameStateModelTestData build() {

        return new GameStateModelTestData(
            PlayerId,
            PlayerCards,
            HandRank,
            PlayerBet,
            WinMultiplier,
            PlayerPayout
        );
    }
}