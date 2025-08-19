package com.platinumcoin.scaffolder.interfaces.rest;

import com.platinumcoin.scaffolder.application.usecase.GenerateArtifactUseCase;
import com.platinumcoin.scaffolder.application.usecase.ListTemplatesUseCase;
import com.platinumcoin.scaffolder.domain.model.TemplateDef;
import com.platinumcoin.scaffolder.interfaces.rest.dto.GenerateRequest;
import com.platinumcoin.scaffolder.interfaces.rest.dto.ParameterDto;
import com.platinumcoin.scaffolder.interfaces.rest.dto.TemplateDto;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TemplateController {

    private final ListTemplatesUseCase listTemplatesUseCase;
    private final GenerateArtifactUseCase generateArtifactUseCase;

    public TemplateController(ListTemplatesUseCase listTemplatesUseCase, GenerateArtifactUseCase generateArtifactUseCase) {
        this.listTemplatesUseCase = listTemplatesUseCase;
        this.generateArtifactUseCase = generateArtifactUseCase;
    }

    @GetMapping("/templates")
    public List<TemplateDto> listTemplates() {
        return listTemplatesUseCase.execute().stream().map(this::toDto).toList();
    }

    @PostMapping(value = "/scaffold", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void scaffold(@Valid @RequestBody GenerateRequest request, HttpServletResponse response) throws Exception {
        var result = generateArtifactUseCase.execute(request.templateId(), request.values());
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + result.fileName() + "\"");
        response.getOutputStream().write(result.bytes());
        response.flushBuffer();
    }

    private TemplateDto toDto(TemplateDef t) {
        var params = t.getParameters().stream()
                .map(p -> new ParameterDto(
                        p.getName(),
                        p.getType(),
                        p.isRequired(),
                        p.getDefaultValue(),
                        p.getRegex(),
                        p.getHelp()
                )).toList();

        return new TemplateDto(t.getId(), t.getName(), t.getVersion(), t.getDescription(), params);
    }
}
