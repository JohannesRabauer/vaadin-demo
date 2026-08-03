package com.example.carconfigurator.service;

import com.example.carconfigurator.domain.CarOrder;
import com.example.carconfigurator.repository.CarOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Business service responsible for turning a finished wizard configuration
 * into a persisted {@link CarOrder}.
 */
@Service
public class CarOrderService {

    private final CarOrderRepository carOrderRepository;

    public CarOrderService(CarOrderRepository carOrderRepository) {
        this.carOrderRepository = carOrderRepository;
    }

    @Transactional
    public CarOrder placeOrder(CarConfigurationState state) {
        CarOrder order = new CarOrder();
        order.setModel(state.getModel());
        order.setVariant(state.getVariant());
        order.setColor(state.getColor());
        order.setEngine(state.getEngine());
        order.setTransmission(state.getTransmission());
        order.setEquipment(state.getSelectedEquipment());
        order.setUpholsteryMaterials(state.getUpholsteryMaterials());
        order.setInteriorOptions(state.getInteriorOptions());
        order.setTotalPrice(state.computeTotalPrice());
        order.setOrderDate(LocalDateTime.now());
        return carOrderRepository.save(order);
    }
}
