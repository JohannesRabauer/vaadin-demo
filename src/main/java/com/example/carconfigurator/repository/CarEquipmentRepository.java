package com.example.carconfigurator.repository;

import com.example.carconfigurator.domain.CarEquipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarEquipmentRepository extends JpaRepository<CarEquipment, Long> {
}
