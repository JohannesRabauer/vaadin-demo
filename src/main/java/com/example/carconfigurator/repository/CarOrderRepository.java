package com.example.carconfigurator.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.carconfigurator.entity.CarOrder;

public interface CarOrderRepository extends JpaRepository<CarOrder, Long> {
}
