package com.example.carconfigurator.repository;

import com.example.carconfigurator.model.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CarModelRepository extends JpaRepository<CarModel, Long> {
    List<CarModel> findBySegment(String segment);
    List<CarModel> findByManufacturer(String manufacturer);
}
