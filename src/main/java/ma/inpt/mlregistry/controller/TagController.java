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
@RequestMapping("/api/tags")
public class TagController {
    private final TagService tags;
    private final MLModelService models;
    public TagController(TagService tags, MLModelService models) {
        this.tags = tags;
        this.models = models;
    }

    @GetMapping
    public ListResponse<String> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) { return tags.list(page, limit); }

    @GetMapping("/{tag}/models")
    public ListResponse<ModelPreview> models(@PathVariable String tag,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int limit) {
        return models.byTag(tag, page, limit);
    }
}
