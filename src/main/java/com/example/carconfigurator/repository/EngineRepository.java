package com.example.carconfigurator.repository;

import com.example.carconfigurator.model.Engine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EngineRepository extends JpaRepository<Engine, Long> {
    List<Engine> findByFuelType(String fuelType);
}
