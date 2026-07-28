package com.example.carconfigurator.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "variant")
public class Variant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceDelta;

    @Column(columnDefinition = "TEXT")
    private String features;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id", nullable = false)
    private CarModel carModel;

    public Variant() {}

    public Variant(String tier, BigDecimal priceDelta, String features, CarModel carModel) {
        this.tier = tier;
        this.priceDelta = priceDelta;
        this.features = features;
        this.carModel = carModel;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    public BigDecimal getPriceDelta() { return priceDelta; }
    public void setPriceDelta(BigDecimal priceDelta) { this.priceDelta = priceDelta; }
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public CarModel getCarModel() { return carModel; }
    public void setCarModel(CarModel carModel) { this.carModel = carModel; }

    @Override
    public String toString() { return tier; }
}
