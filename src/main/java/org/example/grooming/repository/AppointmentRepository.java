package org.example.grooming.repository;

import org.example.grooming.model.AppointmentModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<AppointmentModel, Integer> {

    List<AppointmentModel> findByStatusContainingIgnoreCase(String searchText);
}
