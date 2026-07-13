package com.arconsis.reactive.provisioning;

import com.arconsis.reactive.api.model.ProvisioningRequest;
import com.arconsis.reactive.provisioning.error.InvalidDescriptorException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Parses the YAML {@code descriptor} carried as a string inside a {@link ProvisioningRequest}.
 *
 * <p>The descriptor structure changes with {@code descriptorKind} (a full data-product descriptor
 * vs. a single-component descriptor). This template only checks that the descriptor is present and
 * is well-formed YAML; a real Tech Adapter should map the tree onto its own model and validate the
 * {@code specific} section for the technology it provisions.
 */
@Component
public class DescriptorParser {

    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    public JsonNode parse(ProvisioningRequest request) {
        String descriptor = request.getDescriptor();
        if (descriptor == null || descriptor.isBlank()) {
            throw new InvalidDescriptorException(
                List.of("descriptor is required")
            );
        }
        try {
            return yamlMapper.readTree(descriptor);
        } catch (Exception e) {
            throw new InvalidDescriptorException(
                List.of("descriptor is not valid YAML: " + e.getMessage())
            );
        }
    }
}
