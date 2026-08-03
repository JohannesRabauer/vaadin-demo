package com.example.carconfigurator.service;

import com.example.carconfigurator.domain.CarColor;
import com.example.carconfigurator.domain.CarEquipment;
import com.example.carconfigurator.domain.CarModel;
import com.example.carconfigurator.repository.CarColorRepository;
import com.example.carconfigurator.repository.CarEquipmentRepository;
import com.example.carconfigurator.repository.CarModelRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Seeds the H2 in-memory database with sample models, colors and equipment
 * options every time the application starts.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(CarModelRepository modelRepository,
                                    CarColorRepository colorRepository,
                                    CarEquipmentRepository equipmentRepository) {
        return args -> {
            if (modelRepository.count() == 0) {
                modelRepository.save(new CarModel(
                        "Aurora Sedan",
                        "A refined sedan balancing comfort and efficiency.",
                        new BigDecimal("32000"),
                        "https://images.unsplash.com/photo-1502877338535-766e1452684a?w=600"));
                modelRepository.save(new CarModel(
                        "Titan SUV",
                        "A spacious, rugged SUV built for every terrain.",
                        new BigDecimal("41000"),
                        "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=600"));
                modelRepository.save(new CarModel(
                        "Velocity Coupe",
                        "A sleek, performance-oriented sports coupe.",
                        new BigDecimal("48500"),
                        "https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=600"));
                modelRepository.save(new CarModel(
                        "Meridian Hatchback",
                        "A compact, agile city hatchback with a low running cost.",
                        new BigDecimal("24500"),
                        "https://images.unsplash.com/photo-1518987048-93e29699e79a?w=600"));
            }

            if (colorRepository.count() == 0) {
                colorRepository.save(new CarColor("Arctic White", "#F5F5F5", BigDecimal.ZERO));
                colorRepository.save(new CarColor("Midnight Black", "#0A0A0A", new BigDecimal("450")));
                colorRepository.save(new CarColor("Racing Red", "#C21807", new BigDecimal("650")));
                colorRepository.save(new CarColor("Ocean Blue", "#1B4F72", new BigDecimal("650")));
                colorRepository.save(new CarColor("Titanium Silver", "#A9A9A9", new BigDecimal("500")));
                colorRepository.save(new CarColor("Forest Green", "#1E5631", new BigDecimal("650")));
            }

            if (equipmentRepository.count() == 0) {
                equipmentRepository.save(new CarEquipment("Panoramic Sunroof", "Comfort", new BigDecimal("1200"), null));
                equipmentRepository.save(new CarEquipment("Heated & Ventilated Seats", "Comfort", new BigDecimal("850"), null));
                equipmentRepository.save(new CarEquipment("Premium Sound System", "Entertainment", new BigDecimal("1500"), null));
                equipmentRepository.save(new CarEquipment("360° Camera System", "Safety", new BigDecimal("900"), null));
                equipmentRepository.save(new CarEquipment("Adaptive Cruise Control", "Safety", new BigDecimal("1100"), null));
                equipmentRepository.save(new CarEquipment("Blind Spot Monitoring", "Safety", new BigDecimal("650"), null));
                equipmentRepository.save(new CarEquipment("20-inch Alloy Wheels", "Exterior", new BigDecimal("1400"), null));
                equipmentRepository.save(new CarEquipment("Adaptive LED Headlights", "Exterior", new BigDecimal("750"), null));
                equipmentRepository.save(new CarEquipment("Wireless Phone Charging", "Technology", new BigDecimal("300"), null));
                equipmentRepository.save(new CarEquipment("Head-Up Display", "Technology", new BigDecimal("980"), null));
            }
        };
    }
}
