package com.platinumcoin.scaffolder.application.usecase;

import com.platinumcoin.scaffolder.domain.model.GenerationResult;
import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import com.platinumcoin.scaffolder.domain.ports.TemplateRenderer;
import com.platinumcoin.scaffolder.domain.ports.TemplateRepository;

import java.util.HashMap;
import java.util.Map;

public class GenerateArtifactUseCase {

    private final TemplateRepository repository;
    private final TemplateRenderer renderer;

    public GenerateArtifactUseCase(TemplateRepository repository, TemplateRenderer renderer) {
        this.repository = repository;
        this.renderer = renderer;
    }

    public GenerationResult execute(String templateId, Map<String, Object> values) throws Exception {
        TemplateDef template = repository.findById(templateId);

        // Normalização básica de tipos (ex.: boolean vindo como string)
        Map<String, Object> normalized = new HashMap<>(values);
        Object rawLegacy = normalized.get("legacy");
        if (rawLegacy != null && !(rawLegacy instanceof Boolean)) {
            normalized.put("legacy", Boolean.parseBoolean(String.valueOf(rawLegacy)));
        }

        return renderer.renderToZip(template, normalized);
    }
}
