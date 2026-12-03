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

    INVALID_PLAYER_ID(EErrorCategory.INVALID_INPUT, "The player ID must not be null and must be greater than zero."),
    INVALID_PLAYER_CARDS(EErrorCategory.INVALID_INPUT, "The player card array must not be null or contain null elements."),
    INVALID_HAND_RANK(EErrorCategory.INVALID_INPUT, "The hand rank must not be null."),
    INVALID_PLAYER_BET(EErrorCategory.INVALID_INPUT, "The player bet must not be null, must be greater than zero, and must have at most two decimal places."),
    INVALID_WIN_MULTIPLIER(EErrorCategory.INVALID_INPUT, "The win multiplier must not be null, must be greater than or equal to zero, and must have at most one decimal place."),
    INVALID_PLAYER_PAYOUTS(EErrorCategory.INVALID_INPUT, "The player payout must not be null, must be greater than or equal to zero, and must have at most two decimal places.");
    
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