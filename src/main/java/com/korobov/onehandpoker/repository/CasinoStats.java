package com.korobov.onehandpoker.repository;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Aggregated casino statistics for every stored game.
 *
 * @param gameCount the total number of games.
 * @param playerCount the number of distinct players.
 * @param winCount the number of games the casino won.
 * @param lossCount the number of games the casino lost.
 * @param breakEvenCount the number of games with zero net result.
 * @param grossProfit the sum of the casino's positive net gains.
 * @param grossLoss the sum of the casino's absolute net losses.
 * @param totalProfit the casino's profit after wins and losses.
 */
public record CasinoStats(
        int gameCount,
        int playerCount,
        int winCount,
        int lossCount,
        int breakEvenCount,
        BigDecimal grossProfit,
        BigDecimal grossLoss,
        BigDecimal totalProfit) {

    /**
     * Creates casino statistics.
     *
     * @throws NullPointerException if any financial component is null.
     */
    public CasinoStats {

        Objects.requireNonNull(grossProfit);
        Objects.requireNonNull(grossLoss);
        Objects.requireNonNull(totalProfit);
    }
}
