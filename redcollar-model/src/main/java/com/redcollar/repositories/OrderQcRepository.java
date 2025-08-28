package com.redcollar.repositories;

import com.redcollar.model.OrderQc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderQcRepository extends JpaRepository<OrderQc, Long> {
    Optional<OrderQc> findByOrder_Id(Long orderId);
}
