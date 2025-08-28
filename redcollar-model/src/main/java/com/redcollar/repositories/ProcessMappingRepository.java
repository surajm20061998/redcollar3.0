package com.redcollar.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redcollar.model.*;

@Repository
public interface ProcessMappingRepository extends JpaRepository<ProcessMapping, Long> {
    Optional<ProcessMapping> findByManufProcessId(Long manufProcessId);
}