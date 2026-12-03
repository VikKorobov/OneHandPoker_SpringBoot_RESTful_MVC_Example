package com.korobov.onehandpoker.factory;

import java.util.Objects;

import com.korobov.onehandpoker.utilities.EErrorCategory;
import com.korobov.onehandpoker.utilities.IError;

/**
 * Defines errors related to game model construction.
 * 
 * @see IGameStateFactory
 * @see EErrorCategory
 * @see IError
 */
public enum EFactoryError implements IError {

    ;
    
    private final EErrorCategory code;
    private final String message;

    EFactoryError(EErrorCategory code, String message) {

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