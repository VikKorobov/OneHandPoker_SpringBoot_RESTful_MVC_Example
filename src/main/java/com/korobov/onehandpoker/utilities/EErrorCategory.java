package com.korobov.onehandpoker.utilities;

/**
 * Represents a standardized error code associated with a failed operation.
 *
 * <p>
 * This enum defines common error categories and their corresponding
 * numeric codes, allowing errors from different application components
 * to be mapped consistently to HTTP responses without introducing
 * framework-specific dependencies.
 * </p>
 *
 * @author Korobov Viktor
 * @version 1.0
 */
public enum EErrorCategory {

    /** Indicates that the provided request or input is invalid. */
    INVALID_INPUT,

    /** Indicates that the requested resource could not be found. */
    NOT_FOUND,

    /** Indicates that an unexpected internal error has occurred. */
    INTERNAL_ERROR;
}
