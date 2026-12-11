package org.example.grooming.service;

import org.example.grooming.model.RoleModel;
import org.example.grooming.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    private final RoleRepository repository;

    public RoleService(RoleRepository repository) {
        this.repository = repository;
    }

    public List<RoleModel> getAll() {
        return repository.findAll();
    }

    public RoleModel getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    // поиск: по ID, по тексту или всё сразу
    public List<RoleModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            return repository.findById(searchId).map(List::of).orElse(List.of());
        }
        if (searchText != null && !searchText.isBlank()) {
            return repository.findByRoleNameContainingIgnoreCase(searchText);
        }
        return repository.findAll();
    }

    public RoleModel save(RoleModel item) {
        return repository.save(item);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
