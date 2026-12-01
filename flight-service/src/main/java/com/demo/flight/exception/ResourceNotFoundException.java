package com.demo.flight.exception;

/**
 * Levée lorsqu'une ressource demandée n'existe pas. Mappée en HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
