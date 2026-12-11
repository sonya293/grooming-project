package org.example.grooming.service;

import org.example.grooming.model.ProcedureModel;
import org.example.grooming.repository.ProcedureRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcedureService {

    private final ProcedureRepository repository;

    public ProcedureService(ProcedureRepository repository) {
        this.repository = repository;
    }

    public List<ProcedureModel> getAll() {
        return repository.findAll();
    }

    public ProcedureModel getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    // поиск: по ID, по тексту или всё сразу
    public List<ProcedureModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            return repository.findById(searchId).map(List::of).orElse(List.of());
        }
        if (searchText != null && !searchText.isBlank()) {
            return repository.findByProcedureNameContainingIgnoreCase(searchText);
        }
        return repository.findAll();
    }

    public ProcedureModel save(ProcedureModel item) {
        return repository.save(item);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
