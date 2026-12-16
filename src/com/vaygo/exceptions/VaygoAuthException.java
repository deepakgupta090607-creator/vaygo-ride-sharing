package com.vaygo.exceptions;

public class VaygoAuthException extends Exception {
    public VaygoAuthException(String message) {
        super(message);
    }

    public VaygoAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
