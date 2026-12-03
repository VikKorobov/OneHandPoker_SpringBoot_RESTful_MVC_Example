package com.korobov.onehandpoker.controller.views;

import java.math.BigDecimal;
import java.util.Objects;

import com.korobov.onehandpoker.model.IGameStateModel;

/**
 * Represents a player's game statistics.
 * Break-even games count as neither wins nor losses.
 *
 * @param playerId      the player ID.
 * @param gameCount     the total number of games.
 * @param winCount      the number of games with a net gain.
 * @param lossCount     the number of games with a net loss.
 * @param breakEvenCount the number of games with zero net gain.
 * @param grossProfit the sum of positive net gains.
 * @param grossLoss   the sum of absolute net losses.
 * @param totalProfit   the difference between winnings and losses.
 */
public record PlayerView(
        long playerId,
        int gameCount,
        int winCount,
        int lossCount,
        int breakEvenCount,
        BigDecimal grossProfit,
        BigDecimal grossLoss,
        BigDecimal totalProfit) {

    /**
     * Creates a player statistics view.
     *
     * @throws NullPointerException if any financial component is null.
     */
    public PlayerView {

        Objects.requireNonNull(grossProfit);
        Objects.requireNonNull(grossLoss);
        Objects.requireNonNull(totalProfit);
    }
    
    /**
     * Aggregates a player's games into statistics.
     * Empty input produces zero statistics.
     *
     * @param playerId the player ID.
     * @param games the games already filtered by player ID.
     * @return the player's statistics.
     * @throws NullPointerException if a required value is null.
     */
    public static PlayerView of(long playerId, Iterable<IGameStateModel> games) {

        Objects.requireNonNull(games);

        int gameCount = 0;
        int winCount = 0;
        int lossCount = 0;
        int breakEvenCount = 0;

        BigDecimal grossProfit = BigDecimal.ZERO;
        BigDecimal grossLoss = BigDecimal.ZERO;

        for (IGameStateModel game : games) {

            gameCount++;

            BigDecimal netProfit = game.getPlayerNetProfit();

            if (netProfit.signum() > 0) {

                winCount++;
                grossProfit = grossProfit.add(netProfit);

            }
            else if (netProfit.signum() < 0) {

                lossCount++;
                grossLoss = grossLoss.add(netProfit.abs());
            }
            else {
                breakEvenCount++;
            }
        }

        return new PlayerView(
                playerId,
                gameCount,
                winCount,
                lossCount,
                breakEvenCount,
                grossProfit,
                grossLoss,
                grossProfit.subtract(grossLoss)
        );
    }
}