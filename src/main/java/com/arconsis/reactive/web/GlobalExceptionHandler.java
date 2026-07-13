package com.arconsis.reactive.web;

import com.arconsis.reactive.api.model.ErrorMoreInfo;
import com.arconsis.reactive.api.model.RequestValidationError;
import com.arconsis.reactive.api.model.SystemError;
import com.arconsis.reactive.provisioning.error.InvalidDescriptorException;
import com.arconsis.reactive.provisioning.error.TaskNotFoundException;
import com.arconsis.reactive.provisioning.error.TerminationNotSupportedException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

/**
 * Translates exceptions into the error payloads defined by the Tech Adapter contract:
 * {@code RequestValidationError} for 400 and {@code SystemError} for 500/501.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidDescriptorException.class)
    public ResponseEntity<RequestValidationError> handleInvalidDescriptor(
        InvalidDescriptorException ex
    ) {
        return ResponseEntity.badRequest().body(
            requestValidationError(
                ex.getProblems(),
                "The provisioning request is invalid",
                List.of("Please provide a valid descriptor")
            )
        );
    }

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<RequestValidationError> handleTaskNotFound(
        TaskNotFoundException ex
    ) {
        return ResponseEntity.badRequest().body(
            requestValidationError(
                List.of(ex.getMessage()),
                "There is no operation with the provided token",
                List.of("Please check that the token is correct")
            )
        );
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<RequestValidationError> handleBadInput(
        ServerWebInputException ex
    ) {
        return ResponseEntity.badRequest().body(
            requestValidationError(
                List.of(
                    ex.getReason() != null
                        ? ex.getReason()
                        : "Malformed request"
                ),
                "The request could not be read",
                List.of(
                    "Please check the request body against the API specification"
                )
            )
        );
    }

    @ExceptionHandler(TerminationNotSupportedException.class)
    public ResponseEntity<SystemError> handleTerminationNotSupported(
        TerminationNotSupportedException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(
            systemError(
                ex.getMessage(),
                "Termination Request is not supported",
                List.of(ex.getMessage()),
                List.of("Please contact the Tech Adapter provider")
            )
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<SystemError> handleUnexpected(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            systemError(
                "Internal server error",
                "An internal server error occurred",
                List.of(
                    ex.getMessage() != null
                        ? ex.getMessage()
                        : ex.getClass().getSimpleName()
                ),
                List.of("Please try again later")
            )
        );
    }

    private RequestValidationError requestValidationError(
        List<String> errors,
        String userMessage,
        List<String> solutions
    ) {
        return new RequestValidationError(errors)
            .userMessage(userMessage)
            .moreInfo(new ErrorMoreInfo(errors, solutions));
    }

    private SystemError systemError(
        String error,
        String userMessage,
        List<String> problems,
        List<String> solutions
    ) {
        return new SystemError(error)
            .userMessage(userMessage)
            .moreInfo(new ErrorMoreInfo(problems, solutions));
    }
}
