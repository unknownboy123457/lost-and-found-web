package com.lfis.exception;

/**
 * Base user-defined exception for the Lost and Found Information System.
 */
public class LfisException extends Exception {
    public LfisException(String message) {
        super(message);
    }

    public LfisException(String message, Throwable cause) {
        super(message, cause);
    }
}
