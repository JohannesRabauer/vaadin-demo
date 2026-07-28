package com.example.carconfigurator.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "car_model")
public class CarModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category; // e.g. Sedan, SUV, Coupe

    @Column(nullable = false)
    private BigDecimal basePrice;

    @Column(length = 500)
    private String description;

    public CarModel() {}

    public CarModel(String name, String category, BigDecimal basePrice, String description) {
        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() { return name + " (" + category + ")"; }
}
