package com.example.carconfigurator.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.carconfigurator.entity.CarModel;

public interface CarModelRepository extends JpaRepository<CarModel, Long> {
}
