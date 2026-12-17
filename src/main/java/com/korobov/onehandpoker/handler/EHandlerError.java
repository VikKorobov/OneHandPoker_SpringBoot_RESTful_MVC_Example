package com.korobov.onehandpoker.handler;

import java.util.Objects;

import com.korobov.onehandpoker.utilities.EErrorCategory;
import com.korobov.onehandpoker.utilities.IError;

/**
 * Defines errors related to application workflows.
 * 
 * @see IGameHandler
 * @see EErrorCategory
 * @see IError
 */
public enum EHandlerError implements IError {

    PLAYER_NOT_FOUND(EErrorCategory.NOT_FOUND, "No player exists for the specified player ID.");
    
    private final EErrorCategory code;
    private final String message;

    EHandlerError(EErrorCategory code, String message) {

        this.code = Objects.requireNonNull(code);
        this.message = Objects.requireNonNull(message);
    }

    @Override
    public EErrorCategory getCategory() {

        return code;
    }

    @Override
    public String getMessage() {

        return message;
    }
}