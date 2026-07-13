package com.arconsis.reactive.provisioning.error;

/**
 * Thrown when a status is requested for a token that is not (or no longer) known.
 * Mapped to HTTP 400 with a {@code RequestValidationError} body, as required by the spec.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String token) {
        super("There is no operation with the provided token: " + token);
    }
}
