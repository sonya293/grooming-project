package org.example.grooming.repository;

import org.example.grooming.model.ReviewModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewModel, Integer> {

    List<ReviewModel> findByReviewTextContainingIgnoreCase(String searchText);
}
