package com.platinumcoin.scaffolder.domain.ports;

import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import java.util.List;

public interface TemplateRepository {
    List<TemplateDef> findAll();
    TemplateDef findById(String id);
}
