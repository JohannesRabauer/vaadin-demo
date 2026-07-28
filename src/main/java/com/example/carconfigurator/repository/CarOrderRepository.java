package com.example.carconfigurator.repository;

import com.example.carconfigurator.model.CarOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CarOrderRepository extends JpaRepository<CarOrder, Long> {
    List<CarOrder> findByOrderStatusOrderByOrderedAtDesc(String status);
}
