package com.korobov.onehandpoker.factory;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;

record GameStateFactoryTestData(
    Long playerId,
    Iterable<CardRecord> playerCards,
    BigDecimal playerBet,
    BigDecimal payoutMultiplier
) {}
