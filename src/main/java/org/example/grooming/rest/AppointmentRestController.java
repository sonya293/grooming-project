package org.example.grooming.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.grooming.model.AppointmentModel;
import org.example.grooming.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Записи", description = "REST API: записи")
public class AppointmentRestController {

    private final AppointmentService service;

    public AppointmentRestController(AppointmentService service) {
        this.service = service;
    }

    @Operation(summary = "Получить список (можно искать по searchId или searchText)")
    @GetMapping
    public List<AppointmentModel> getAll(@RequestParam(required = false) Integer searchId,
                                    @RequestParam(required = false) String searchText) {
        return service.search(searchId, searchText);
    }

    @Operation(summary = "Получить запись по ID")
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentModel> getById(@PathVariable Integer id) {
        AppointmentModel item = service.getById(id);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Создать запись")
    @PostMapping
    public AppointmentModel create(@Valid @RequestBody AppointmentModel item) {
        item.setAppointmentId(null);
        return service.save(item);
    }

    @Operation(summary = "Обновить запись")
    @PutMapping("/{id}")
    public ResponseEntity<AppointmentModel> update(@PathVariable Integer id,
                                         @Valid @RequestBody AppointmentModel item) {
        AppointmentModel old = service.getById(id);
        if (old == null) return ResponseEntity.notFound().build();
        old.setUser(item.getUser());
        old.setDog(item.getDog());
        old.setGroomer(item.getGroomer());
        old.setProcedure(item.getProcedure());
        old.setStartDatetime(item.getStartDatetime());
        old.setEndDatetime(item.getEndDatetime());
        old.setStatus(item.getStatus());
        old.setTotalPrice(item.getTotalPrice());
        old.setCustomerComment(item.getCustomerComment());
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
