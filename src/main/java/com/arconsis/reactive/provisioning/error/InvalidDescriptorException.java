package com.arconsis.reactive.provisioning.error;

import java.util.List;

/**
 * Thrown when an incoming provisioning request cannot be accepted (e.g. missing or malformed
 * descriptor). Mapped to HTTP 400 with a {@code RequestValidationError} body.
 */
public class InvalidDescriptorException extends RuntimeException {

    private final List<String> problems;

    public InvalidDescriptorException(List<String> problems) {
        super(String.join("; ", problems));
        this.problems = List.copyOf(problems);
    }

    public List<String> getProblems() {
        return problems;
    }
}
