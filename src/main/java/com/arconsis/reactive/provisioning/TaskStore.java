package com.arconsis.reactive.provisioning;

import com.arconsis.reactive.api.model.ProvisioningStatus;
import com.arconsis.reactive.api.model.ReverseProvisioningStatus;
import com.arconsis.reactive.api.model.ValidationStatus;
import com.arconsis.reactive.provisioning.error.TaskNotFoundException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * In-memory store for asynchronous task results, keyed by the token returned to the caller.
 *
 * <p>This is deliberately simple so the template runs with no external infrastructure. For a
 * production Tech Adapter, replace it with a shared, durable store (e.g. Redis or a database) so
 * tokens survive restarts and work across multiple replicas.
 */
@Component
public class TaskStore {

    private final Map<String, ValidationStatus> validations =
        new ConcurrentHashMap<>();
    private final Map<String, ProvisioningStatus> provisionings =
        new ConcurrentHashMap<>();
    private final Map<String, ReverseProvisioningStatus> reverseProvisionings =
        new ConcurrentHashMap<>();

    public String newToken() {
        return UUID.randomUUID().toString();
    }

    public String putValidation(ValidationStatus status) {
        String token = newToken();
        validations.put(token, status);
        return token;
    }

    public ValidationStatus getValidation(String token) {
        ValidationStatus status = validations.get(token);
        if (status == null) {
            throw new TaskNotFoundException(token);
        }
        return status;
    }

    public String putProvisioning(ProvisioningStatus status) {
        String token = newToken();
        provisionings.put(token, status);
        return token;
    }

    public ProvisioningStatus getProvisioning(String token) {
        ProvisioningStatus status = provisionings.get(token);
        if (status == null) {
            throw new TaskNotFoundException(token);
        }
        return status;
    }

    public String putReverseProvisioning(ReverseProvisioningStatus status) {
        String token = newToken();
        reverseProvisionings.put(token, status);
        return token;
    }

    public ReverseProvisioningStatus getReverseProvisioning(String token) {
        ReverseProvisioningStatus status = reverseProvisionings.get(token);
        if (status == null) {
            throw new TaskNotFoundException(token);
        }
        return status;
    }
}
