package com.arconsis.reactive.provisioning;

import com.arconsis.reactive.api.model.ProvisioningRequest;
import com.arconsis.reactive.api.model.ProvisioningStatus;
import com.arconsis.reactive.api.model.ReverseProvisioningRequest;
import com.arconsis.reactive.api.model.ReverseProvisioningStatus;
import com.arconsis.reactive.api.model.UpdateAclRequest;
import com.arconsis.reactive.api.model.ValidationInfo;
import com.arconsis.reactive.api.model.ValidationResult;
import com.arconsis.reactive.api.model.ValidationStatus;
import com.arconsis.reactive.provisioning.error.TerminationNotSupportedException;
import java.util.Map;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Business logic of the Tech Adapter.
 *
 * <p>Every method here is a working stub: it parses/validates the incoming descriptor and returns a
 * successful result. Replace the bodies marked with {@code TODO} with the real interaction with your
 * target technology (create buckets, grant permissions, import existing resources, ...).
 *
 * <p>The synchronous provision/unprovision/updateacl methods return a {@code COMPLETED}
 * {@link ProvisioningStatus} directly (HTTP 200). If an operation becomes long-running, switch the
 * corresponding controller method to store a task via {@link TaskStore} and return its token
 * (HTTP 202); the {@code /v1/provision/{token}/status} endpoint already polls that store.
 */
@Service
public class ProvisioningService {

    private final DescriptorParser descriptorParser;
    private final TaskStore taskStore;

    public ProvisioningService(
        DescriptorParser descriptorParser,
        TaskStore taskStore
    ) {
        this.descriptorParser = descriptorParser;
        this.taskStore = taskStore;
    }

    /** POST /v1/validate — synchronous validation. */
    public Mono<ValidationResult> validate(ProvisioningRequest request) {
        return Mono.fromCallable(() -> {
            descriptorParser.parse(request);
            // TODO: validate the descriptor's `specific` section against your technology's rules.
            return new ValidationResult().valid(true);
        });
    }

    /** POST /v2/validate — asynchronous validation; returns a polling token. */
    public Mono<String> asyncValidate(ProvisioningRequest request) {
        return validate(request).map(result ->
            taskStore.putValidation(
                new ValidationStatus()
                    .status(ValidationStatus.StatusEnum.COMPLETED)
                    .info(new ValidationInfo(result))
            )
        );
    }

    /** GET /v2/validate/{token}/status */
    public Mono<ValidationStatus> getValidationStatus(String token) {
        return Mono.fromCallable(() -> taskStore.getValidation(token));
    }

    /** POST /v1/provision */
    public Mono<ProvisioningStatus> provision(ProvisioningRequest request) {
        return Mono.fromCallable(() -> {
            descriptorParser.parse(request);
            // TODO: create the resource in your target technology here.
            return completed();
        });
    }

    /** POST /v1/unprovision */
    public Mono<ProvisioningStatus> unprovision(ProvisioningRequest request) {
        return Mono.fromCallable(() -> {
            descriptorParser.parse(request);
            // TODO: destroy the resource (honour request.getRemoveData() for the underlying data).
            return completed();
        });
    }

    /** POST /v1/updateacl */
    public Mono<ProvisioningStatus> updateAcl(UpdateAclRequest request) {
        return Mono.fromCallable(() -> {
            // TODO: reconcile the resource ACL with the full identity list in request.getRefs().
            return completed();
        });
    }

    /** GET /v1/provision/{token}/status */
    public Mono<ProvisioningStatus> getStatus(String token) {
        return Mono.fromCallable(() -> taskStore.getProvisioning(token));
    }

    /** DELETE /v1/provision/{token} — termination is not supported by this template. */
    public Mono<ProvisioningStatus> terminate(String token) {
        // TODO: if your technology can stop a running task, implement it and return TERMINATED.
        return Mono.error(new TerminationNotSupportedException());
    }

    /** POST /v1/reverse-provisioning */
    public Mono<ReverseProvisioningStatus> reverseProvision(
        ReverseProvisioningRequest request
    ) {
        return Mono.fromCallable(() ->
            new ReverseProvisioningStatus()
                .status(ReverseProvisioningStatus.StatusEnum.COMPLETED)
                // TODO: read the live resource and return the catalog-info.yaml field updates.
                .updates(Map.of())
        );
    }

    /** GET /v1/reverse-provisioning/{token}/status */
    public Mono<ReverseProvisioningStatus> getReverseProvisioningStatus(
        String token
    ) {
        return Mono.fromCallable(() -> taskStore.getReverseProvisioning(token));
    }

    private ProvisioningStatus completed() {
        return new ProvisioningStatus().status(
            ProvisioningStatus.StatusEnum.COMPLETED
        );
    }
}
