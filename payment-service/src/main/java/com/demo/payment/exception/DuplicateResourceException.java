package com.demo.payment.exception;

/**
 * Levée lorsqu'on tente de créer/modifier une ressource qui violerait une contrainte d'unicité.
 * Mappée en HTTP 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
