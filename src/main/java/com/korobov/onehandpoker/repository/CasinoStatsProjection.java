package com.korobov.onehandpoker.repository;

import java.math.BigDecimal;

/**
 * Database projection of aggregated casino statistics.
 */
public interface CasinoStatsProjection {

    long getGameCount();

    long getPlayerCount();

    long getWinCount();

    long getLossCount();

    long getBreakEvenCount();

    BigDecimal getGrossProfit();

    BigDecimal getGrossLoss();
}
