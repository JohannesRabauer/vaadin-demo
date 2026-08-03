package com.example.carconfigurator.repository;

import com.example.carconfigurator.domain.CarOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarOrderRepository extends JpaRepository<CarOrder, Long> {
}
