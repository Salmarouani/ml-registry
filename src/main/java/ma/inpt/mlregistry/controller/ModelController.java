package ma.inpt.mlregistry.controller;

import jakarta.validation.Valid;
import ma.inpt.mlregistry.dto.request.*;
import ma.inpt.mlregistry.dto.response.*;
import ma.inpt.mlregistry.service.*;
import ma.inpt.mlregistry.util.ApiParams;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.*;

@RestController
@RequestMapping("/api/models")
public class ModelController {
    private final MLModelService service;
    private final EvaluationService evaluations;

    public ModelController(MLModelService service, EvaluationService evaluations) {
        this.service = service;
        this.evaluations = evaluations;
    }

    @PostMapping
    public ResponseEntity<ModelResponse> create(@Valid @RequestBody ModelCreateRequest request) {
        ModelResponse result = service.create(request);
        return ResponseEntity.created(URI.create("/api/models/" + result.id())).body(result);
    }

    @GetMapping
    public ListResponse<ModelPreview> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) { return service.list(page, limit); }

    @GetMapping("/{id}")
    public ModelResponse get(@PathVariable String id) { return service.get(ApiParams.id(id)); }

    @PatchMapping("/{id}")
    public ModelResponse update(@PathVariable String id, @Valid @RequestBody ModelUpdateRequest request) {
        return service.update(ApiParams.id(id), request);
    }

    @DeleteMapping("/{id}")
    public Map<String, UUID> delete(@PathVariable String id) {
        return Map.of("id", service.delete(ApiParams.id(id)));
    }

    @GetMapping("/{id}/evaluations")
    public ListResponse<EvaluationResponse> modelEvaluations(@PathVariable String id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int limit) {
        return evaluations.byModel(ApiParams.id(id), page, limit);
    }
}
