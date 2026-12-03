package com.korobov.onehandpoker.model;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;

record GameStateModelTestData(
    Long playerId,
    Iterable<CardRecord> playerCards,
    EHandRank handRank,
    BigDecimal playerBet,
    BigDecimal payoutMultiplier
) {}