package org.example.grooming.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.grooming.model.DogModel;
import org.example.grooming.service.DogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dogs")
@Tag(name = "Собаки", description = "REST API: собаки")
public class DogRestController {

    private final DogService service;

    public DogRestController(DogService service) {
        this.service = service;
    }

    @Operation(summary = "Получить список (можно искать по searchId или searchText)")
    @GetMapping
    public List<DogModel> getAll(@RequestParam(required = false) Integer searchId,
                                    @RequestParam(required = false) String searchText) {
        return service.search(searchId, searchText);
    }

    @Operation(summary = "Получить запись по ID")
    @GetMapping("/{id}")
    public ResponseEntity<DogModel> getById(@PathVariable Integer id) {
        DogModel item = service.getById(id);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Создать запись")
    @PostMapping
    public DogModel create(@Valid @RequestBody DogModel item) {
        item.setDogId(null);
        return service.save(item);
    }

    @Operation(summary = "Обновить запись")
    @PutMapping("/{id}")
    public ResponseEntity<DogModel> update(@PathVariable Integer id,
                                         @Valid @RequestBody DogModel item) {
        DogModel old = service.getById(id);
        if (old == null) return ResponseEntity.notFound().build();
        old.setOwner(item.getOwner());
        old.setDogName(item.getDogName());
        old.setBreed(item.getBreed());
        old.setWeight(item.getWeight());
        old.setAge(item.getAge());
        old.setNotes(item.getNotes());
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
