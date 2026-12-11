package org.example.grooming.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.grooming.model.ReviewModel;
import org.example.grooming.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Отзывы", description = "REST API: отзывы")
public class ReviewRestController {

    private final ReviewService service;

    public ReviewRestController(ReviewService service) {
        this.service = service;
    }

    @Operation(summary = "Получить список (можно искать по searchId или searchText)")
    @GetMapping
    public List<ReviewModel> getAll(@RequestParam(required = false) Integer searchId,
                                    @RequestParam(required = false) String searchText) {
        return service.search(searchId, searchText);
    }

    @Operation(summary = "Получить запись по ID")
    @GetMapping("/{id}")
    public ResponseEntity<ReviewModel> getById(@PathVariable Integer id) {
        ReviewModel item = service.getById(id);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Создать запись")
    @PostMapping
    public ReviewModel create(@Valid @RequestBody ReviewModel item) {
        item.setReviewId(null);
        return service.save(item);
    }

    @Operation(summary = "Обновить запись")
    @PutMapping("/{id}")
    public ResponseEntity<ReviewModel> update(@PathVariable Integer id,
                                         @Valid @RequestBody ReviewModel item) {
        ReviewModel old = service.getById(id);
        if (old == null) return ResponseEntity.notFound().build();
        old.setUser(item.getUser());
        old.setRating(item.getRating());
        old.setReviewText(item.getReviewText());
        return ResponseEntity.ok(service.save(old));
    }

    @Operation(summary = "Удалить запись")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (service.getById(id) == null) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.ok().build();
    }
}
