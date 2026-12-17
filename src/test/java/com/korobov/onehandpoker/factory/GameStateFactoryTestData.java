package com.korobov.onehandpoker.factory;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

record GameStateFactoryTestData(
    Long playerId,
    Iterable<CardRecord> playerCards,
    EHandRank handRank,
    BigDecimal playerBet,
    BigDecimal payoutMultiplier
) {}
