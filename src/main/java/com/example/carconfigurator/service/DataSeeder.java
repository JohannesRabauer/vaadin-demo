package com.example.carconfigurator.service;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.carconfigurator.entity.CarModel;
import com.example.carconfigurator.entity.ColorOption;
import com.example.carconfigurator.entity.Equipment;
import com.example.carconfigurator.repository.CarModelRepository;
import com.example.carconfigurator.repository.ColorOptionRepository;
import com.example.carconfigurator.repository.EquipmentRepository;

/**
 * Seeds the in-memory H2 database with demo data on application startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final CarModelRepository carModelRepository;
    private final ColorOptionRepository colorOptionRepository;
    private final EquipmentRepository equipmentRepository;

    public DataSeeder(CarModelRepository carModelRepository, ColorOptionRepository colorOptionRepository,
            EquipmentRepository equipmentRepository) {
        this.carModelRepository = carModelRepository;
        this.colorOptionRepository = colorOptionRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    public void run(String... args) {
        if (carModelRepository.count() == 0) {
            carModelRepository.save(new CarModel("Falcon Sedan", "Sedan",
                    "A refined, aerodynamic sedan built for comfortable long-distance cruising.",
                    new BigDecimal("28900")));
            carModelRepository.save(new CarModel("Nimbus SUV", "SUV",
                    "A spacious, all-terrain SUV with commanding road presence and generous cargo room.",
                    new BigDecimal("35900")));
            carModelRepository.save(new CarModel("Vortex Coupe", "Coupe",
                    "A sleek two-door coupe with a low center of gravity and sport-tuned chassis.",
                    new BigDecimal("32900")));
            carModelRepository.save(new CarModel("Horizon Hatchback", "Hatchback",
                    "A nimble, efficient hatchback ideal for city driving and easy parking.",
                    new BigDecimal("22900")));
        }

        if (colorOptionRepository.count() == 0) {
            colorOptionRepository.save(new ColorOption("Midnight Black", "#0a0a0a"));
            colorOptionRepository.save(new ColorOption("Glacier White", "#f5f5f5"));
            colorOptionRepository.save(new ColorOption("Racing Red", "#c8102e"));
            colorOptionRepository.save(new ColorOption("Ocean Blue", "#1c3f94"));
            colorOptionRepository.save(new ColorOption("Titanium Silver", "#9a9a9a"));
        }

        if (equipmentRepository.count() == 0) {
            equipmentRepository.save(new Equipment("Panoramic Sunroof", "Comfort", new BigDecimal("1200"), null));
            equipmentRepository.save(new Equipment("Premium Sound System", "Infotainment", new BigDecimal("950"), null));
            equipmentRepository.save(new Equipment("Adaptive Cruise Control", "Safety", new BigDecimal("1400"), null));
            equipmentRepository.save(new Equipment("360° Parking Camera", "Safety", new BigDecimal("800"), null));
            equipmentRepository.save(new Equipment("Heated & Ventilated Seats", "Comfort", new BigDecimal("650"), null));
            equipmentRepository.save(new Equipment("20-inch Alloy Wheels", "Exterior", new BigDecimal("1100"), null));
            equipmentRepository.save(new Equipment("Wireless Charging Pad", "Infotainment", new BigDecimal("250"), null));
            equipmentRepository.save(new Equipment("Head-Up Display", "Infotainment", new BigDecimal("900"), null));
            equipmentRepository.save(new Equipment("Adaptive LED Headlights", "Exterior", new BigDecimal("700"), null));
            equipmentRepository.save(new Equipment("Towing Package", "Utility", new BigDecimal("550"), null));
        }
    }
}
