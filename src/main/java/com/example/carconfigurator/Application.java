package com.example.carconfigurator;

import com.example.carconfigurator.domain.*;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
@Theme("lumo")
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    CommandLineRunner seedDatabase(CarModelRepository models,
                                   CarColorRepository colors,
                                   EquipmentRepository equipment) {
        return args -> {
            // --- Car Models ---
            models.save(new CarModel(
                    "Apex Sedan",
                    "Sedan",
                    new BigDecimal("28500"),
                    "A refined four-door sedan with sleek aerodynamics and a spacious interior."
            ));
            models.save(new CarModel(
                    "Zenith SUV",
                    "SUV",
                    new BigDecimal("42000"),
                    "A commanding all-wheel-drive SUV built for adventure and everyday comfort."
            ));
            models.save(new CarModel(
                    "Volt Coupe",
                    "Coupe",
                    new BigDecimal("35000"),
                    "A bold two-door coupe with sport-tuned suspension and a driver-first cockpit."
            ));

            // --- Colors ---
            colors.save(new CarColor("Midnight Black",   "#1a1a1a", new BigDecimal("0")));
            colors.save(new CarColor("Glacier White",    "#f5f5f5", new BigDecimal("500")));
            colors.save(new CarColor("Crimson Red",      "#c0392b", new BigDecimal("750")));
            colors.save(new CarColor("Ocean Blue",       "#1a5276", new BigDecimal("750")));

            // --- Equipment ---
            equipment.save(new Equipment("Panoramic Sunroof",    "Comfort",    new BigDecimal("1800"), null));
            equipment.save(new Equipment("Heated Seats",         "Comfort",    new BigDecimal("900"),  null));
            equipment.save(new Equipment("Adaptive Cruise Control", "Safety",  new BigDecimal("1200"), null));
            equipment.save(new Equipment("Lane Keep Assist",     "Safety",     new BigDecimal("600"),  null));
            equipment.save(new Equipment("Wireless Charging Pad","Technology", new BigDecimal("400"),  null));
            equipment.save(new Equipment("360° Camera System",   "Technology", new BigDecimal("1100"), null));
            equipment.save(new Equipment("Sport Body Kit",       "Exterior",   new BigDecimal("2200"), null));
            equipment.save(new Equipment("20\" Alloy Wheels",    "Exterior",   new BigDecimal("1600"), null));
        };
    }
}
