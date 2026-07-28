package com.example.carconfigurator.repository;

import com.example.carconfigurator.model.CarColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CarColorRepository extends JpaRepository<CarColor, Long> {
    List<CarColor> findByColorType(String colorType);
}
