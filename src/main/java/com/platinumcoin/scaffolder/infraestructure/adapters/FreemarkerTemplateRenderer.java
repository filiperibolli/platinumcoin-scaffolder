package com.platinumcoin.scaffolder.infraestructure.adapters;

import com.platinumcoin.scaffolder.domain.model.GenerationResult;
import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import com.platinumcoin.scaffolder.domain.ports.TemplateRenderer;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.Version;
import org.zeroturnaround.zip.ZipUtil;

import java.io.File;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;

public class FreemarkerTemplateRenderer implements TemplateRenderer {

    private final Path templatesRoot;
    private final Configuration cfg;

    public FreemarkerTemplateRenderer(String templatesPath) throws IOException {
        this.templatesRoot = Paths.get(templatesPath).toAbsolutePath().normalize();
        this.cfg = new Configuration(new Version("2.3.33"));
        this.cfg.setDefaultEncoding("UTF-8");
        this.cfg.setDirectoryForTemplateLoading(this.templatesRoot.toFile());

        // Importante para gerar código/config (computer-language):
        // Garante que booleans saiam como true/false (sem depender de boolean_format legado).
        this.cfg.setBooleanFormat("c");
        // Opcionalmente, números em formato computável:
        // this.cfg.setNumberFormat("computer");
    }

    @Override
    public GenerationResult renderToZip(TemplateDef template, Map<String, Object> values) throws Exception {
        Path templateDir = templatesRoot.resolve(template.getId());
        if (!Files.exists(templateDir)) throw new IllegalArgumentException("Template não encontrado: " + template.getId());

        Path tempDir = Files.createTempDirectory("scaffold-");
        try {
            Files.walk(templateDir)
                    .filter(Files::isRegularFile)
                    .forEach(source -> {
                        String rel = templateDir.relativize(source).toString();
                        if (rel.equals("template.yaml")) return;

                        try {
                            String targetRel = transformPath(rel, values);
                            Path target = tempDir.resolve(targetRel).normalize();

                            // Segurança: impede path traversal
                            if (!target.startsWith(tempDir)) {
                                throw new SecurityException("Path inválido: " + targetRel);
                            }

                            Files.createDirectories(target.getParent());

                            if (rel.endsWith(".ftl")) {
                                String loadPath = template.getId() + "/" + rel;
                                Template ftl = cfg.getTemplate(loadPath);
                                String fileName = stripFtlExtension(target.getFileName().toString());
                                Path finalTarget = target.resolveSibling(fileName);
                                try (var out = new OutputStreamWriter(Files.newOutputStream(finalTarget))) {
                                    ftl.process(values, out);
                                }
                            } else {
                                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                            }
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });

            File zipFile = File.createTempFile(template.getId() + "-", ".zip");
            ZipUtil.pack(tempDir.toFile(), zipFile);
            byte[] bytes = Files.readAllBytes(zipFile.toPath());

            String fileName = template.getId() + "-" + String.valueOf(values.getOrDefault("artifactId", "project")) + ".zip";
            return new GenerationResult(fileName, bytes);

        } finally {
            try (var paths = Files.walk(tempDir)) {
                paths.sorted((a,b) -> b.getNameCount() - a.getNameCount())
                        .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
            } catch (Exception ignored) {}
        }
    }

    private String stripFtlExtension(String name) {
        return name.endsWith(".ftl") ? name.substring(0, name.length() - 4) : name;
    }

    private String transformPath(String relPath, Map<String,Object> values) {
        String pkg = String.valueOf(values.getOrDefault("package", "com.example.demo"));
        String pkgPath = pkg.replace('.', '/');
        return relPath.replace("__packagePath__", pkgPath);
    }
}
