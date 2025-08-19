package com.platinumcoin.scaffolder.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record GenerateRequest(
        @NotBlank String templateId,
        @NotNull Map<String, Object> values
) {}
