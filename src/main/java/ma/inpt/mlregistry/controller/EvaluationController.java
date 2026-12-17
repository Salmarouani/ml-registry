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
@RequestMapping("/api/evaluations")
public class EvaluationController {
    private final EvaluationService service;

    public EvaluationController(EvaluationService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<EvaluationResponse> create(@Valid @RequestBody EvaluationCreateRequest request) {
        return ResponseEntity.status(201).body(service.create(request));
    }

    @GetMapping
    public ListResponse<EvaluationResponse> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) { return service.list(page, limit); }

    @DeleteMapping("/{id}")
    public Map<String, UUID> delete(@PathVariable String id) {
        return Map.of("id", service.delete(ApiParams.id(id)));
    }
}
