package com.example.carconfigurator.repository;

import com.example.carconfigurator.model.Transmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransmissionRepository extends JpaRepository<Transmission, Long> {
    List<Transmission> findByType(String type);
}
