package com.example.carconfigurator.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.carconfigurator.entity.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
}
