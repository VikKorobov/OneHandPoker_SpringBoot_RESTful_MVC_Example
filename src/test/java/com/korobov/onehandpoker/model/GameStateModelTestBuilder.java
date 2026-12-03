package com.korobov.onehandpoker.model;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.hand;
import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimal;

record GameStateModelTestData(
    Long validPlayerId,
    CardRecord[] validPlayerCards,
    EHandRank validHandRank,
    BigDecimal validPlayerBet,
    BigDecimal validWinMultiplier,
    BigDecimal validPlayerPayout
) {

    static GameStateModelTestData valid() {

        return new GameStateModelTestData(
            1L,
            hand("TH JH QH KH AH"),
            EHandRank.ROYAL_FLUSH,
            decimal("10.00"),
            decimal("250"),
            decimal("2500.00")
        );
    }

    GameStateModelTestData withPlayerId(Long testPlayerId) {

        return new GameStateModelTestData(
            testPlayerId,
            validPlayerCards,
            validHandRank,
            validPlayerBet,
            validWinMultiplier,
            validPlayerPayout
        );
    }

    GameStateModelTestData withPlayerCards(CardRecord[] testPlayerCards) {

        return new GameStateModelTestData(
            validPlayerId,
            testPlayerCards,
            validHandRank,
            validPlayerBet,
            validWinMultiplier,
            validPlayerPayout
        );
    }

    GameStateModelTestData withHandRank(EHandRank testHandRank) {

        return new GameStateModelTestData(
            validPlayerId,
            validPlayerCards,
            testHandRank,
            validPlayerBet,
            validWinMultiplier,
            validPlayerPayout
        );
    }

    GameStateModelTestData withPlayerBet(BigDecimal testPlayerBet) {

        return new GameStateModelTestData(
            validPlayerId,
            validPlayerCards,
            validHandRank,
            testPlayerBet,
            validWinMultiplier,
            validPlayerPayout
        );
    }

    GameStateModelTestData withWinMultiplier(BigDecimal testWinMultiplier) {

        return new GameStateModelTestData(
            validPlayerId,
            validPlayerCards,
            validHandRank,
            validPlayerBet,
            testWinMultiplier,
            validPlayerPayout
        );
    }

    GameStateModelTestData withPlayerPayout(BigDecimal testPlayerPayout) {

        return new GameStateModelTestData(
            validPlayerId,
            validPlayerCards,
            validHandRank,
            validPlayerBet,
            validWinMultiplier,
            testPlayerPayout
        );
    }
}