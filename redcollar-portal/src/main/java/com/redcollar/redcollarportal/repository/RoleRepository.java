package com.redcollar.redcollarportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.redcollar.redcollarportal.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String roleName);
}
