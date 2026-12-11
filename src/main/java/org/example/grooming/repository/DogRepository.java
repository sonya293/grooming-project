package org.example.grooming.repository;

import org.example.grooming.model.DogModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DogRepository extends JpaRepository<DogModel, Integer> {

    List<DogModel> findByDogNameContainingIgnoreCase(String searchText);
}
