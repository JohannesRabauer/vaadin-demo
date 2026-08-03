package com.example.carconfigurator.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.carconfigurator.entity.CarOrder;
import com.example.carconfigurator.repository.CarOrderRepository;

/**
 * Business service responsible for persisting finalized car orders.
 */
@Service
public class OrderService {

    private final CarOrderRepository carOrderRepository;

    public OrderService(CarOrderRepository carOrderRepository) {
        this.carOrderRepository = carOrderRepository;
    }

    @Transactional
    public CarOrder placeOrder(CarOrder order) {
        order.setOrderDate(LocalDateTime.now());
        return carOrderRepository.save(order);
    }
}
