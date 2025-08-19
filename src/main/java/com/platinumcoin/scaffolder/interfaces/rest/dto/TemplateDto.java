package com.platinumcoin.scaffolder.interfaces.rest.dto;

import java.util.List;

public record TemplateDto(
        String id,
        String name,
        String version,
        String description,
        List<ParameterDto> parameters
) {}
