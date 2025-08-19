package com.platinumcoin.scaffolder.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@Builder
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Parameter {
    private final String name;
    private final String type;
    private final boolean required;
    private final String defaultValue;
    private final String regex;
    private final String help;
}
