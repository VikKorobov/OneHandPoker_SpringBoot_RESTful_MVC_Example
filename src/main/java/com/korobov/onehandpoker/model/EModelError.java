package com.korobov.onehandpoker.model;

import java.util.Objects;

import com.korobov.onehandpoker.utilities.EErrorCategory;
import com.korobov.onehandpoker.utilities.IError;

/**
 * Defines errors related to invalid game model data.
 * 
 * @see IGameStateModel
 * @see EErrorCategory
 * @see IError
 */
public enum EModelError implements IError {

    INVALID_PLAYER_ID(EErrorCategory.INVALID_INPUT, "The player ID must be greater than zero and not null."),
    INVALID_PLAYER_CARDS(EErrorCategory.INVALID_INPUT, "The player must have exactly five distinct, non-null cards."),
    INVALID_GAME_RESULT(EErrorCategory.INVALID_INPUT, "The game result must not be null."),
    INVALID_PLAYER_BET(EErrorCategory.INVALID_INPUT, "The player bet must be positive and not null and have no more than two decimal places."),
    INVALID_PLAYER_BET_SCALE(EErrorCategory.INVALID_INPUT, "The player bet must have no more than two decimal places."),
    INVALID_WIN_MULTIPLIER(EErrorCategory.INVALID_INPUT, "The win multiplier must be non-negative and not null."),
    INVALID_WIN_MULTIPLIER_SCALE(EErrorCategory.INVALID_INPUT, "The win multiplier must have no more than one decimal place."),
    INVALID_PLAYER_WINNINGS(EErrorCategory.INVALID_INPUT, "The player winnings must be non-negative and not null and have no more than two decimal places."),
    INCONSISTENT_GAME_RESULT(EErrorCategory.INVALID_INPUT, "The game result must correspond to the player cards."),
    INCONSISTENT_PLAYER_WINNINGS(EErrorCategory.INVALID_INPUT, "The player winnings must equal the player bet multiplied by the win multiplier."),
    DUPLICATE_PLAYER_CARDS(EErrorCategory.INVALID_INPUT, "The player cards must be distinct.");
  
    private final EErrorCategory category;
    private final String message;

    EModelError(EErrorCategory category, String message) {

        this.category = Objects.requireNonNull(category);
        this.message = Objects.requireNonNull(message);
    }

    @Override
    public EErrorCategory getCategory() {

        return category;
    }

    @Override
    public String getMessage() {

        return message;
    }
}