package com.platinumcoin.scaffolder.infraestructure.adapters;

import com.platinumcoin.scaffolder.domain.model.Parameter;
import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import com.platinumcoin.scaffolder.domain.ports.TemplateRepository;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class FsTemplateRepository implements TemplateRepository {

    private final Path templatesPath;

    public FsTemplateRepository(String templatesPath) {
        this.templatesPath = Paths.get(templatesPath).toAbsolutePath().normalize();
    }

    @Override
    public List<TemplateDef> findAll() {
        try (var dirs = Files.list(templatesPath)) {
            return dirs.filter(Files::isDirectory)
                    .map(this::readTemplateMeta)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erro listando templates", e);
        }
    }

    @Override
    public TemplateDef findById(String id) {
        var dir = templatesPath.resolve(id);
        if (!Files.exists(dir)) throw new NoSuchElementException("Template não encontrado: " + id);
        var meta = readTemplateMeta(dir);
        if (meta == null) throw new NoSuchElementException("template.yaml inválido para " + id);
        return meta;
    }

    @SuppressWarnings("unchecked")
    private TemplateDef readTemplateMeta(Path dir) {
        var yamlFile = dir.resolve("template.yaml");
        if (!Files.exists(yamlFile)) return null;
        try {
            var yaml = new Yaml();
            try (var in = Files.newInputStream(yamlFile)) {
                Map<String,Object> data = yaml.load(in);
                String id = (String) data.get("id");
                String name = (String) data.get("name");
                String version = String.valueOf(data.get("version"));
                String description = (String) data.get("description");

                List<Map<String,Object>> params = (List<Map<String,Object>>) data.getOrDefault("parameters", List.of());
                var parameterList = params.stream().map(p -> new Parameter(
                        (String) p.get("name"),
                        (String) p.getOrDefault("type", "string"),
                        Boolean.TRUE.equals(p.get("required")),
                        p.get("default") != null ? String.valueOf(p.get("default")) : null,
                        p.get("regex") != null ? String.valueOf(p.get("regex")) : null,
                        p.get("help") != null ? String.valueOf(p.get("help")) : null
                )).toList();

                return new TemplateDef(id, name, version, description, parameterList);
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha lendo " + yamlFile + ": " + e.getMessage(), e);
        }
    }
}
