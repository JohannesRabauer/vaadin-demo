package com.example.carconfigurator.service;

import com.example.carconfigurator.model.*;
import com.example.carconfigurator.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CarModelRepository carModelRepository;
    private final VariantRepository variantRepository;
    private final EngineRepository engineRepository;
    private final TransmissionRepository transmissionRepository;
    private final CarColorRepository carColorRepository;
    private final EquipmentRepository equipmentRepository;

    public DataSeeder(CarModelRepository carModelRepository,
                      VariantRepository variantRepository,
                      EngineRepository engineRepository,
                      TransmissionRepository transmissionRepository,
                      CarColorRepository carColorRepository,
                      EquipmentRepository equipmentRepository) {
        this.carModelRepository = carModelRepository;
        this.variantRepository = variantRepository;
        this.engineRepository = engineRepository;
        this.transmissionRepository = transmissionRepository;
        this.carColorRepository = carColorRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Bean
    public CommandLineRunner seedDatabase() {
        return args -> {
            log.info("Seeding database with initial data...");

            // --- Car Models ---
            CarModel alphaX = new CarModel("Alpha X", "Veloce", "A dynamic sports sedan with cutting-edge performance.", new BigDecimal("42000.00"), "Sedan");
            CarModel grandTour = new CarModel("Grand Tour", "Veloce", "Premium SUV built for adventures and family comfort.", new BigDecimal("55000.00"), "SUV");
            CarModel urbanPulse = new CarModel("Urban Pulse", "Veloce", "Agile city hatchback with modern connectivity.", new BigDecimal("28000.00"), "Hatchback");
            carModelRepository.save(alphaX);
            carModelRepository.save(grandTour);
            carModelRepository.save(urbanPulse);

            // --- Variants for Alpha X ---
            variantRepository.save(new Variant("Base", new BigDecimal("0.00"), "17\" Alloy wheels, LED headlights, 8\" infotainment, Cruise control", alphaX));
            variantRepository.save(new Variant("Sport", new BigDecimal("4500.00"), "19\" Sport wheels, Sport suspension, Alcantara seats, Performance exhaust, Paddle shifters", alphaX));
            variantRepository.save(new Variant("Luxury", new BigDecimal("9000.00"), "20\" wheels, Panoramic roof, Leather seats, Heads-up display, Harman Kardon audio", alphaX));

            // --- Variants for Grand Tour ---
            variantRepository.save(new Variant("Base", new BigDecimal("0.00"), "18\" Alloy wheels, 7-seat layout, Roof rails, Reverse camera", grandTour));
            variantRepository.save(new Variant("Sport", new BigDecimal("5500.00"), "21\" wheels, Sport body kit, Panoramic sunroof, Air suspension", grandTour));
            variantRepository.save(new Variant("Luxury", new BigDecimal("11000.00"), "Nappa leather, Massage seats, 4-zone climate, Night-vision assist, Burmester audio", grandTour));

            // --- Variants for Urban Pulse ---
            variantRepository.save(new Variant("Base", new BigDecimal("0.00"), "16\" Alloy wheels, Touchscreen radio, Rear parking sensors", urbanPulse));
            variantRepository.save(new Variant("Sport", new BigDecimal("3000.00"), "18\" Sport wheels, Sport seats, Keyless entry, Wireless charging", urbanPulse));
            variantRepository.save(new Variant("Luxury", new BigDecimal("6500.00"), "Leather trim, Heated seats, 360° camera, Premium sound system", urbanPulse));

            // --- Engines ---
            engineRepository.save(new Engine("2.0L Turbo Petrol", "Petrol", 245, "2.0L", new BigDecimal("0.00")));
            engineRepository.save(new Engine("3.0L V6 Petrol", "Petrol", 380, "3.0L", new BigDecimal("5500.00")));
            engineRepository.save(new Engine("2.0L TDI Diesel", "Diesel", 190, "2.0L", new BigDecimal("1200.00")));
            engineRepository.save(new Engine("3.0L TDI Diesel", "Diesel", 286, "3.0L", new BigDecimal("4800.00")));
            engineRepository.save(new Engine("Pure Electric 204hp", "Electric", 204, "N/A", new BigDecimal("3000.00")));
            engineRepository.save(new Engine("Pure Electric 408hp Dual Motor", "Electric", 408, "N/A", new BigDecimal("8500.00")));
            engineRepository.save(new Engine("2.0L Plug-In Hybrid", "Hybrid", 305, "2.0L", new BigDecimal("6000.00")));

            // --- Transmissions ---
            transmissionRepository.save(new Transmission("6-Speed Manual", "Manual", 6, new BigDecimal("0.00")));
            transmissionRepository.save(new Transmission("8-Speed Automatic", "Automatic", 8, new BigDecimal("1800.00")));
            transmissionRepository.save(new Transmission("7-Speed DCT", "DCT", 7, new BigDecimal("2200.00")));
            transmissionRepository.save(new Transmission("CVT", "CVT", 0, new BigDecimal("1500.00")));

            // --- Colors ---
            carColorRepository.save(new CarColor("Pearl White", "#F5F5F0", new BigDecimal("0.00"), "Solid"));
            carColorRepository.save(new CarColor("Midnight Black", "#1A1A1A", new BigDecimal("750.00"), "Metallic"));
            carColorRepository.save(new CarColor("Velocity Red", "#C0392B", new BigDecimal("750.00"), "Metallic"));
            carColorRepository.save(new CarColor("Ocean Blue", "#2471A3", new BigDecimal("750.00"), "Metallic"));
            carColorRepository.save(new CarColor("Storm Grey", "#5D6D7E", new BigDecimal("750.00"), "Metallic"));
            carColorRepository.save(new CarColor("Champagne Gold", "#D4AC0D", new BigDecimal("1500.00"), "Pearl"));
            carColorRepository.save(new CarColor("British Racing Green", "#1E4D2B", new BigDecimal("1500.00"), "Pearl"));

            // --- Equipment ---
            equipmentRepository.save(new Equipment("Adaptive Cruise Control", "Safety", new BigDecimal("1200.00"), "Intelligent speed adaptation with stop-and-go function", null));
            equipmentRepository.save(new Equipment("Lane Departure Warning", "Safety", new BigDecimal("600.00"), "Active lane-keeping assist with haptic feedback", null));
            equipmentRepository.save(new Equipment("Blind Spot Monitoring", "Safety", new BigDecimal("800.00"), "Radar-based side traffic detection system", null));
            equipmentRepository.save(new Equipment("360 Surround Camera", "Safety", new BigDecimal("950.00"), "4-camera bird-eye view parking assistance system", null));
            equipmentRepository.save(new Equipment("Premium Sound System", "Comfort", new BigDecimal("1800.00"), "14-speaker Harman Kardon surround audio", null));
            equipmentRepository.save(new Equipment("Panoramic Sunroof", "Comfort", new BigDecimal("2100.00"), "Full-length glass roof with tilt-and-slide function", null));
            equipmentRepository.save(new Equipment("Heated and Ventilated Seats", "Comfort", new BigDecimal("1400.00"), "Front seat heating and cooling with memory position", null));
            equipmentRepository.save(new Equipment("Wireless Phone Charging", "Technology", new BigDecimal("350.00"), "15W Qi wireless charging pad with phone holder", null));
            equipmentRepository.save(new Equipment("Head-Up Display", "Technology", new BigDecimal("900.00"), "Colour HUD projecting speed and navigation", null));
            equipmentRepository.save(new Equipment("Sport Exhaust System", "Sport", new BigDecimal("1600.00"), "Titanium-tipped dual exhaust with active sound valve", null));
            equipmentRepository.save(new Equipment("Sport Suspension Package", "Sport", new BigDecimal("2400.00"), "Adaptive dampers with Sport/Track/Comfort modes", null));
            equipmentRepository.save(new Equipment("Tow Package", "Convenience", new BigDecimal("900.00"), "Factory tow hitch rated to 2000kg with wiring harness", null));

            log.info("Database seeding complete. {} models, {} colors, {} equipment items loaded.",
                    carModelRepository.count(), carColorRepository.count(), equipmentRepository.count());
        };
    }
}
