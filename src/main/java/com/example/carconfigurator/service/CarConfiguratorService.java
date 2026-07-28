package com.example.carconfigurator.service;

import com.example.carconfigurator.model.*;
import com.example.carconfigurator.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CarConfiguratorService {

    private final CarModelRepository carModelRepository;
    private final VariantRepository variantRepository;
    private final CarColorRepository carColorRepository;
    private final EngineRepository engineRepository;
    private final TransmissionRepository transmissionRepository;
    private final EquipmentRepository equipmentRepository;
    private final CarOrderRepository carOrderRepository;

    public CarConfiguratorService(CarModelRepository carModelRepository,
                                  VariantRepository variantRepository,
                                  CarColorRepository carColorRepository,
                                  EngineRepository engineRepository,
                                  TransmissionRepository transmissionRepository,
                                  EquipmentRepository equipmentRepository,
                                  CarOrderRepository carOrderRepository) {
        this.carModelRepository = carModelRepository;
        this.variantRepository = variantRepository;
        this.carColorRepository = carColorRepository;
        this.engineRepository = engineRepository;
        this.transmissionRepository = transmissionRepository;
        this.equipmentRepository = equipmentRepository;
        this.carOrderRepository = carOrderRepository;
    }

    public List<CarModel> getAllModels() {
        return carModelRepository.findAll();
    }

    public List<Variant> getVariantsForModel(CarModel model) {
        return variantRepository.findByCarModel(model);
    }

    public List<CarColor> getAllColors() {
        return carColorRepository.findAll();
    }

    public List<Engine> getAllEngines() {
        return engineRepository.findAll();
    }

    public List<Transmission> getAllTransmissions() {
        return transmissionRepository.findAll();
    }

    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    public BigDecimal calculateTotal(CarModel model, Variant variant, CarColor color,
                                     Engine engine, Transmission transmission,
                                     List<Equipment> selectedEquipment) {
        BigDecimal total = model != null ? model.getBasePrice() : BigDecimal.ZERO;
        if (variant != null) total = total.add(variant.getPriceDelta());
        if (color != null) total = total.add(color.getPriceDelta());
        if (engine != null) total = total.add(engine.getPriceDelta());
        if (transmission != null) total = total.add(transmission.getPriceDelta());
        if (selectedEquipment != null) {
            for (Equipment eq : selectedEquipment) {
                total = total.add(eq.getPriceDelta());
            }
        }
        return total;
    }

    @Transactional
    public CarOrder placeOrder(CarOrder order) {
        return carOrderRepository.save(order);
    }

    public List<CarOrder> getAllOrders() {
        return carOrderRepository.findAll();
    }
}
