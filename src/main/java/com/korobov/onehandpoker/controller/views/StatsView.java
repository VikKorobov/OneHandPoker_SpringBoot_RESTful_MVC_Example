package com.korobov.onehandpoker.controller.views;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.korobov.onehandpoker.model.IGameStateModel;

/**
 * Represents global game statistics from the casino's perspective.
 * Break-even games count as neither wins nor losses.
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
public record StatsView(
        int gameCount,
        int playerCount,
        int winCount,
        int lossCount,
        int breakEvenCount,
        BigDecimal grossProfit,
        BigDecimal grossLoss,
        BigDecimal totalProfit) {

    /**
     * Creates a global statistics view.
     *
     * @throws NullPointerException if any financial component is null.
     */
    public StatsView {

        Objects.requireNonNull(grossProfit);
        Objects.requireNonNull(grossLoss);
        Objects.requireNonNull(totalProfit);
    }
    
    /**
     * Aggregates games into global statistics.
     * Empty input produces zero statistics.
     *
     * @param games the games to aggregate.
     * @return the global statistics.
     * @throws NullPointerException if a required value is null.
     */
    public static StatsView of(Iterable<IGameStateModel> games) {

        Objects.requireNonNull(games);

        int gameCount = 0;
        int winCount = 0;
        int lossCount = 0;
        int breakEvenCount = 0;

        Set<Long> playerIds = new HashSet<>();

        BigDecimal grossProfit = BigDecimal.ZERO;
        BigDecimal grossLoss = BigDecimal.ZERO;

        for (IGameStateModel game : games) {

            gameCount++;
            playerIds.add(game.getPlayerId());

            BigDecimal casinoNetProfit = game.getPlayerNetProfit().negate();

            if (casinoNetProfit.signum() > 0) {

                winCount++;
                grossProfit = grossProfit.add(casinoNetProfit);
            } 
            else if (casinoNetProfit.signum() < 0) {

                lossCount++;
                grossLoss = grossLoss.add(casinoNetProfit.abs());
            } 
            else {

                breakEvenCount++;
            }
        }

        return new StatsView(
                gameCount,
                playerIds.size(),
                winCount,
                lossCount,
                breakEvenCount,
                grossProfit,
                grossLoss,
                grossProfit.subtract(grossLoss)
        );
    }

    /**
     * Creates a statistics view from already aggregated casino values.
     *
     * @param gameCount the total number of games.
     * @param playerCount the number of distinct players.
     * @param winCount the number of games the casino won.
     * @param lossCount the number of games the casino lost.
     * @param breakEvenCount the number of games with zero net result.
     * @param grossProfit the sum of the casino's positive net gains.
     * @param grossLoss the sum of the casino's absolute net losses.
     * @param totalProfit the casino's profit after wins and losses.
     * @return the global statistics.
     */
    public static StatsView of(
            int gameCount,
            int playerCount,
            int winCount,
            int lossCount,
            int breakEvenCount,
            BigDecimal grossProfit,
            BigDecimal grossLoss,
            BigDecimal totalProfit) {

        return new StatsView(
                gameCount,
                playerCount,
                winCount,
                lossCount,
                breakEvenCount,
                grossProfit,
                grossLoss,
                totalProfit
        );
    }
}
