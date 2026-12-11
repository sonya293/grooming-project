package org.example.grooming.service;

import org.example.grooming.model.GroomerModel;
import org.example.grooming.repository.GroomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroomerService {

    private final GroomerRepository repository;

    public GroomerService(GroomerRepository repository) {
        this.repository = repository;
    }

    public List<GroomerModel> getAll() {
        return repository.findAll();
    }

    public GroomerModel getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    // поиск: по ID, по тексту или всё сразу
    public List<GroomerModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            return repository.findById(searchId).map(List::of).orElse(List.of());
        }
        if (searchText != null && !searchText.isBlank()) {
            return repository.findByFullNameContainingIgnoreCase(searchText);
        }
        return repository.findAll();
    }

    public GroomerModel save(GroomerModel item) {
        return repository.save(item);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
