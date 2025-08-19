package com.platinumcoin.scaffolder.domain.ports;

import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import com.platinumcoin.scaffolder.domain.model.GenerationResult;

import java.util.Map;

public interface TemplateRenderer {
    GenerationResult renderToZip(TemplateDef template, Map<String, Object> values) throws Exception;
}
