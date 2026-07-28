package com.example.carconfigurator.service;

import com.example.carconfigurator.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CarConfiguratorService {

    private final CarModelRepository modelRepository;
    private final CarColorRepository colorRepository;
    private final EquipmentRepository equipmentRepository;
    private final CarOrderRepository orderRepository;

    public CarConfiguratorService(CarModelRepository modelRepository,
                                  CarColorRepository colorRepository,
                                  EquipmentRepository equipmentRepository,
                                  CarOrderRepository orderRepository) {
        this.modelRepository = modelRepository;
        this.colorRepository = colorRepository;
        this.equipmentRepository = equipmentRepository;
        this.orderRepository = orderRepository;
    }

    public List<CarModel> getAllModels() {
        return modelRepository.findAll();
    }

    public List<CarColor> getAllColors() {
        return colorRepository.findAll();
    }

    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    @Transactional
    public CarOrder placeOrder(CarOrder order) {
        order.setOrderedAt(LocalDateTime.now());
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        // Calculate total price
        BigDecimal total = order.getCarModel().getBasePrice();

        // Add variant surcharge
        total = total.add(variantPrice(order.getVariant()));

        // Add color price
        total = total.add(order.getColor().getPriceDelta());

        // Add engine surcharge
        total = total.add(enginePrice(order.getEngineType()));

        // Add equipment
        for (Equipment e : order.getEquipment()) {
            total = total.add(e.getPriceDelta());
        }

        order.setTotalPrice(total);
        return orderRepository.save(order);
    }

    public BigDecimal computeTotalPrice(CarModel model, String variant, CarColor color,
                                        String engineType, List<Equipment> equipment) {
        BigDecimal total = model.getBasePrice();
        total = total.add(variantPrice(variant));
        total = total.add(color.getPriceDelta());
        total = total.add(enginePrice(engineType));
        for (Equipment e : equipment) {
            total = total.add(e.getPriceDelta());
        }
        return total;
    }

    private BigDecimal variantPrice(String variant) {
        return switch (variant) {
            case "Sport"   -> new BigDecimal("5000");
            case "Luxury"  -> new BigDecimal("12000");
            default        -> BigDecimal.ZERO; // Base
        };
    }

    private BigDecimal enginePrice(String engineType) {
        return switch (engineType) {
            case "Hybrid"   -> new BigDecimal("4000");
            case "Electric" -> new BigDecimal("8000");
            case "Diesel"   -> new BigDecimal("1500");
            default         -> BigDecimal.ZERO; // Petrol
        };
    }
}
