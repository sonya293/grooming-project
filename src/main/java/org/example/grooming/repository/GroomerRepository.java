package org.example.grooming.repository;

import org.example.grooming.model.GroomerModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroomerRepository extends JpaRepository<GroomerModel, Integer> {

    List<GroomerModel> findByFullNameContainingIgnoreCase(String searchText);
}
