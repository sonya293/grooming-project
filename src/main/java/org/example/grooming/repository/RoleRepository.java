package org.example.grooming.repository;

import org.example.grooming.model.RoleModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleModel, Integer> {

    List<RoleModel> findByRoleNameContainingIgnoreCase(String searchText);
}
