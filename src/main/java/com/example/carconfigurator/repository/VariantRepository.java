package com.example.carconfigurator.repository;

import com.example.carconfigurator.model.Variant;
import com.example.carconfigurator.model.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VariantRepository extends JpaRepository<Variant, Long> {
    List<Variant> findByCarModel(CarModel carModel);
    List<Variant> findByCarModelId(Long carModelId);
}
