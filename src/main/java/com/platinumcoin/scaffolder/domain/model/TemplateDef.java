package com.platinumcoin.scaffolder.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Builder
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TemplateDef {
    private final String id;
    private final String name;
    private final String version;
    private final String description;
    private final List<Parameter> parameters;
}
