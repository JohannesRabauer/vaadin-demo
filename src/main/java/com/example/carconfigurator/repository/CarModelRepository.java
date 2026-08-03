package com.example.carconfigurator.repository;

import com.example.carconfigurator.domain.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarModelRepository extends JpaRepository<CarModel, Long> {
}
