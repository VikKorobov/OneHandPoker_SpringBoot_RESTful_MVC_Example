package com.korobov.onehandpoker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.korobov.onehandpoker.model.GameStateModel;

/**
 * Defines the intended Spring Data JPA repository contract
 * for the concrete game state entity.
 *
 * <p>
 * This interface represents the framework-specific persistence
 * mechanism used by the game state repository implementation.
 * </p>
 *
 * <p>
 * Application components should access persistent game data
 * through {@link IGameStateRepository} rather than depending
 * directly on this interface.
 * </p>
 *
 * @see IGameStateRepository
 */
public interface IGameStateJPARepository extends JpaRepository<GameStateModel, Long>{

    /**
     * Aggregates casino statistics without loading every stored game.
     *
     * @return the aggregated casino statistics.
     */
    @Query(value = """
        SELECT
            COUNT(*) AS "gameCount",
            COUNT(DISTINCT player_id) AS "playerCount",
            COALESCE(SUM(CASE WHEN trunc(player_bet * payout_multiplier, 2) < player_bet THEN 1 ELSE 0 END), 0) AS "winCount",
            COALESCE(SUM(CASE WHEN trunc(player_bet * payout_multiplier, 2) > player_bet THEN 1 ELSE 0 END), 0) AS "lossCount",
            COALESCE(SUM(CASE WHEN trunc(player_bet * payout_multiplier, 2) = player_bet THEN 1 ELSE 0 END), 0) AS "breakEvenCount",
            COALESCE(SUM(CASE WHEN trunc(player_bet * payout_multiplier, 2) < player_bet THEN player_bet - trunc(player_bet * payout_multiplier, 2) ELSE 0 END), 0) AS "grossProfit",
            COALESCE(SUM(CASE WHEN trunc(player_bet * payout_multiplier, 2) > player_bet THEN trunc(player_bet * payout_multiplier, 2) - player_bet ELSE 0 END), 0) AS "grossLoss"
        FROM game_state_model
        """, nativeQuery = true)
    CasinoStatsProjection summarize();
}
