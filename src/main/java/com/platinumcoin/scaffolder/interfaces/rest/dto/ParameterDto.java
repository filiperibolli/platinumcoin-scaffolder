package com.platinumcoin.scaffolder.interfaces.rest.dto;

public record ParameterDto(
        String name,
        String type,
        boolean required,
        String defaultValue,
        String regex,
        String help
) {}
