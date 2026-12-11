package org.example.grooming.repository;

import org.example.grooming.model.ProcedureModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProcedureRepository extends JpaRepository<ProcedureModel, Integer> {

    List<ProcedureModel> findByProcedureNameContainingIgnoreCase(String searchText);
}
