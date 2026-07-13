package com.arconsis.reactive.web;

import com.arconsis.reactive.api.TechAdapterApi;
import com.arconsis.reactive.api.model.ProvisioningRequest;
import com.arconsis.reactive.api.model.ProvisioningStatus;
import com.arconsis.reactive.api.model.ReverseProvisioningRequest;
import com.arconsis.reactive.api.model.ReverseProvisioningStatus;
import com.arconsis.reactive.api.model.UpdateAclRequest;
import com.arconsis.reactive.api.model.ValidationResult;
import com.arconsis.reactive.api.model.ValidationStatus;
import com.arconsis.reactive.provisioning.ProvisioningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Implements the generated {@link TechAdapterApi} contract. Request mappings, path variables and
 * body binding are inherited from the interface; this class only wires each endpoint to
 * {@link ProvisioningService}.
 *
 * <p>Note on the async endpoints: because several operations declare both a JSON body (200) and a
 * text/plain token (202) response, the generator fixes the return type to the JSON body. This
 * template answers those endpoints synchronously (200). {@code asyncValidate} is the exception — the
 * generator types it as {@code String}, so it returns a real 202 token.
 */
@RestController
public class TechAdapterController implements TechAdapterApi {

    private final ProvisioningService service;

    public TechAdapterController(ProvisioningService service) {
        this.service = service;
    }

    @Override
    public Mono<ResponseEntity<ValidationResult>> validate(
            Mono<ProvisioningRequest> provisioningRequest, ServerWebExchange exchange) {
        return provisioningRequest.flatMap(service::validate).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<String>> asyncValidate(
            Mono<ProvisioningRequest> provisioningRequest, ServerWebExchange exchange) {
        return provisioningRequest.flatMap(service::asyncValidate)
                .map(token -> ResponseEntity.accepted().body(token));
    }

    @Override
    public Mono<ResponseEntity<ValidationStatus>> getValidationStatus(
            String token, ServerWebExchange exchange) {
        return service.getValidationStatus(token).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ProvisioningStatus>> provision(
            Mono<ProvisioningRequest> provisioningRequest, ServerWebExchange exchange) {
        return provisioningRequest.flatMap(service::provision).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ProvisioningStatus>> unprovision(
            Mono<ProvisioningRequest> provisioningRequest, ServerWebExchange exchange) {
        return provisioningRequest.flatMap(service::unprovision).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ProvisioningStatus>> updateacl(
            Mono<UpdateAclRequest> updateAclRequest, ServerWebExchange exchange) {
        return updateAclRequest.flatMap(service::updateAcl).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ProvisioningStatus>> getStatus(
            String token, ServerWebExchange exchange) {
        return service.getStatus(token).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ProvisioningStatus>> terminateProvisioning(
            String token, ServerWebExchange exchange) {
        return service.terminate(token).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ReverseProvisioningStatus>> runReverseProvisioning(
            Mono<ReverseProvisioningRequest> reverseProvisioningRequest, ServerWebExchange exchange) {
        return reverseProvisioningRequest.flatMap(service::reverseProvision).map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ReverseProvisioningStatus>> getReverseProvisioningStatus(
            String token, ServerWebExchange exchange) {
        return service.getReverseProvisioningStatus(token).map(ResponseEntity::ok);
    }
}
