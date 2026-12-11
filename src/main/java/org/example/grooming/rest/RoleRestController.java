package org.example.grooming.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.grooming.model.RoleModel;
import org.example.grooming.service.RoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Роли", description = "REST API: роли")
public class RoleRestController {

    private final RoleService service;

    public RoleRestController(RoleService service) {
        this.service = service;
    }

    @Operation(summary = "Получить список (можно искать по searchId или searchText)")
    @GetMapping
    public List<RoleModel> getAll(@RequestParam(required = false) Integer searchId,
                                    @RequestParam(required = false) String searchText) {
        return service.search(searchId, searchText);
    }

    @Operation(summary = "Получить запись по ID")
    @GetMapping("/{id}")
    public ResponseEntity<RoleModel> getById(@PathVariable Integer id) {
        RoleModel item = service.getById(id);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Создать запись")
    @PostMapping
    public RoleModel create(@Valid @RequestBody RoleModel item) {
        item.setRoleId(null);
        return service.save(item);
    }

    @Operation(summary = "Обновить запись")
    @PutMapping("/{id}")
    public ResponseEntity<RoleModel> update(@PathVariable Integer id,
                                         @Valid @RequestBody RoleModel item) {
        RoleModel old = service.getById(id);
        if (old == null) return ResponseEntity.notFound().build();
        old.setRoleName(item.getRoleName());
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
