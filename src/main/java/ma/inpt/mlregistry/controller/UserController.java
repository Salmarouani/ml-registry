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
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    private final MLModelService models;
    private final EvaluationService evaluations;

    public UserController(UserService service, MLModelService models, EvaluationService evaluations) {
        this.service = service;
        this.models = models;
        this.evaluations = evaluations;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse result = service.createUser(request);
        return ResponseEntity.created(URI.create("/api/users/" + result.id())).body(result);
    }

    @GetMapping
    public ResponseEntity<ListResponse<UserPreview>> getAllUsers(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getAllUsers(page, limit));
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable String id) { return service.getUserById(ApiParams.id(id)); }

    @PatchMapping("/{id}")
    public UserResponse updateUser(@PathVariable String id, @Valid @RequestBody UserUpdateRequest request) {
        return service.updateUser(ApiParams.id(id), request);
    }

    @DeleteMapping("/{id}")
    public Map<String, UUID> deleteUser(@PathVariable String id) {
        return Map.of("id", service.deleteUser(ApiParams.id(id)));
    }

    @GetMapping("/{id}/models")
    public ListResponse<ModelPreview> userModels(@PathVariable String id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int limit) {
        return models.byOwner(ApiParams.id(id), page, limit);
    }

    @GetMapping("/{id}/evaluations")
    public ListResponse<EvaluationResponse> userEvaluations(@PathVariable String id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int limit) {
        return evaluations.byAuthor(ApiParams.id(id), page, limit);
    }
}
