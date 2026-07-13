package com.arconsis.reactive.provisioning.error;

/**
 * Thrown by {@code terminateProvisioning} when this Tech Adapter does not support stopping a
 * running task. Mapped to HTTP 501 with a {@code SystemError} body, as required by the spec.
 */
public class TerminationNotSupportedException extends RuntimeException {

    public TerminationNotSupportedException() {
        super(
            "The Tech Adapter does not support the termination of the provision/unprovision task"
        );
    }
}
