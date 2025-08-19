package com.platinumcoin.scaffolder.infraestructure.config;

import com.platinumcoin.scaffolder.application.usecase.GenerateArtifactUseCase;
import com.platinumcoin.scaffolder.application.usecase.ListTemplatesUseCase;
import com.platinumcoin.scaffolder.domain.ports.TemplateRenderer;
import com.platinumcoin.scaffolder.domain.ports.TemplateRepository;
import com.platinumcoin.scaffolder.infraestructure.adapters.FreemarkerTemplateRenderer;
import com.platinumcoin.scaffolder.infraestructure.adapters.FsTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeansConfig {

    @Bean
    TemplateRepository templateRepository(@Value("${scaffolder.templatesPath}") String path) {
        return new FsTemplateRepository(path);
    }

    @Bean
    TemplateRenderer templateRenderer(@Value("${scaffolder.templatesPath}") String path) throws Exception {
        return new FreemarkerTemplateRenderer(path);
    }

    @Bean
    ListTemplatesUseCase listTemplatesUseCase(TemplateRepository repo) {
        return new ListTemplatesUseCase(repo);
    }

    @Bean
    GenerateArtifactUseCase generateArtifactUseCase(TemplateRepository repo, TemplateRenderer renderer) {
        return new GenerateArtifactUseCase(repo, renderer);
    }
}
