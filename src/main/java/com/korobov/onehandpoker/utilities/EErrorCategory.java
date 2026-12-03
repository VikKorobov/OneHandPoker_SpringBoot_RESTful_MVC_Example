package com.korobov.onehandpoker.utilities;

/**
 * Represents standardized categories of application errors.
 *
 * <p>
 * These categories allow errors originating from different
 * application components to be handled uniformly without
 * introducing dependencies on communication protocols
 * or application frameworks.
 * </p>
 */
public enum EErrorCategory {

    /** Indicates that the provided request or input is invalid. */
    INVALID_INPUT,

    /** Indicates that the requested resource could not be found. */
    NOT_FOUND,

    /** Indicates that an unexpected internal error has occurred. */
    INTERNAL_ERROR;
}
