package com.korobov.onehandpoker.controller;

import java.util.Objects;

import com.korobov.onehandpoker.utilities.EErrorCategory;
import com.korobov.onehandpoker.utilities.IError;

/**
 * Defines errors related to request handling and response generation.
 * 
 * @see IGameController
 * @see EErrorCategory
 * @see IError
 */
public enum EControllerError implements IError {

    ;
    
    private final EErrorCategory code;
    private final String message;

    EControllerError(EErrorCategory code, String message) {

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
