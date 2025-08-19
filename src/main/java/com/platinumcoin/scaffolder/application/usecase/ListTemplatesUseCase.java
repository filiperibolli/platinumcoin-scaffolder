package com.platinumcoin.scaffolder.application.usecase;

import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import com.platinumcoin.scaffolder.domain.ports.TemplateRepository;

import java.util.List;

public class ListTemplatesUseCase {

    private final TemplateRepository repository;

    public ListTemplatesUseCase(TemplateRepository repository) {
        this.repository = repository;
    }

    public List<TemplateDef> execute() {
        return repository.findAll();
    }
}
