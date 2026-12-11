package org.example.grooming.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.grooming.model.ProcedureModel;
import org.example.grooming.service.ProcedureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/procedures")
@Tag(name = "Процедуры", description = "REST API: процедуры")
public class ProcedureRestController {

    private final ProcedureService service;

    public ProcedureRestController(ProcedureService service) {
        this.service = service;
    }

    @Operation(summary = "Получить список (можно искать по searchId или searchText)")
    @GetMapping
    public List<ProcedureModel> getAll(@RequestParam(required = false) Integer searchId,
                                    @RequestParam(required = false) String searchText) {
        return service.search(searchId, searchText);
    }

    @Operation(summary = "Получить запись по ID")
    @GetMapping("/{id}")
    public ResponseEntity<ProcedureModel> getById(@PathVariable Integer id) {
        ProcedureModel item = service.getById(id);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Создать запись")
    @PostMapping
    public ProcedureModel create(@Valid @RequestBody ProcedureModel item) {
        item.setProcedureId(null);
        return service.save(item);
    }

    @Operation(summary = "Обновить запись")
    @PutMapping("/{id}")
    public ResponseEntity<ProcedureModel> update(@PathVariable Integer id,
                                         @Valid @RequestBody ProcedureModel item) {
        ProcedureModel old = service.getById(id);
        if (old == null) return ResponseEntity.notFound().build();
        old.setProcedureName(item.getProcedureName());
        old.setCategory(item.getCategory());
        old.setDescription(item.getDescription());
        old.setPrice(item.getPrice());
        old.setDurationMinutes(item.getDurationMinutes());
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
