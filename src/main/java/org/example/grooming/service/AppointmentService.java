package org.example.grooming.service;

import org.example.grooming.model.AppointmentModel;
import org.example.grooming.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository repository;

    public AppointmentService(AppointmentRepository repository) {
        this.repository = repository;
    }

    public List<AppointmentModel> getAll() {
        return repository.findAll();
    }

    public AppointmentModel getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    // поиск: по ID, по тексту или всё сразу
    public List<AppointmentModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            return repository.findById(searchId).map(List::of).orElse(List.of());
        }
        if (searchText != null && !searchText.isBlank()) {
            return repository.findByStatusContainingIgnoreCase(searchText);
        }
        return repository.findAll();
    }

    public AppointmentModel save(AppointmentModel item) {
        return repository.save(item);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
