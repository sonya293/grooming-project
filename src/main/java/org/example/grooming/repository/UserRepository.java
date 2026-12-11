package org.example.grooming.repository;

import org.example.grooming.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserModel, Integer> {

    List<UserModel> findByUsernameContainingIgnoreCase(String searchText);

    Optional<UserModel> findByUsername(String username);
}
