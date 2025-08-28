package com.redcollar.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redcollar.model.User;

// This repository file is for User table CRUD
// JpaRepository<Table name(entity), Primary key type>
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByName(String name);

    Optional<User> findByEmail(String email);

    Boolean existsByName(String name);
  
    Boolean existsByEmail(String email);
}
