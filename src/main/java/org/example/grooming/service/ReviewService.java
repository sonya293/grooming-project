package org.example.grooming.service;

import org.example.grooming.model.ReviewModel;
import org.example.grooming.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    public List<ReviewModel> getAll() {
        return repository.findAll();
    }

    public ReviewModel getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    // поиск: по ID, по тексту или всё сразу
    public List<ReviewModel> search(Integer searchId, String searchText) {
        if (searchId != null) {
            return repository.findById(searchId).map(List::of).orElse(List.of());
        }
        if (searchText != null && !searchText.isBlank()) {
            return repository.findByReviewTextContainingIgnoreCase(searchText);
        }
        return repository.findAll();
    }

    public ReviewModel save(ReviewModel item) {
        return repository.save(item);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
