package com.bank.exception;

/**
 * Exception thrown when a requested message is not found.
 * 
 * This exception is used to indicate that a message with the specified
 * identifier does not exist in the system.
 */
public class MessageNotFoundException extends RuntimeException {

    public MessageNotFoundException(String message) {
        super(message);
    }

    public MessageNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}