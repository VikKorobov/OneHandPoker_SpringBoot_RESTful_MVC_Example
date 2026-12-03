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

    ;
    
    private final EErrorCategory code;
    private final String message;

    EModelError(EErrorCategory code, String message) {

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