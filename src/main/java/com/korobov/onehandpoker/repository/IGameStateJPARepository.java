package com.korobov.onehandpoker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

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
    
}
