package com.example.carconfigurator.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * A finalized customer order for a fully configured car, ready to be persisted
 * once the wizard summary is confirmed.
 */
@Entity
@Table(name = "car_order")
public class CarOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "model_id")
    private CarModel model;

    @Enumerated(EnumType.STRING)
    private VariantTier variant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "color_id")
    private CarColor color;

    @Enumerated(EnumType.STRING)
    private EngineType engine;

    @Enumerated(EnumType.STRING)
    private TransmissionType transmission;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "car_order_equipment",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id"))
    private Set<CarEquipment> equipment = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "car_order_upholstery", joinColumns = @JoinColumn(name = "order_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "material")
    private Set<UpholsteryMaterial> upholsteryMaterials = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "car_order_interior_options", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyColumn(name = "category")
    @Column(name = "selection")
    private Map<String, String> interiorOptions = new HashMap<>();

    private BigDecimal totalPrice;

    private LocalDateTime orderDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CarModel getModel() {
        return model;
    }

    public void setModel(CarModel model) {
        this.model = model;
    }

    public VariantTier getVariant() {
        return variant;
    }

    public void setVariant(VariantTier variant) {
        this.variant = variant;
    }

    public CarColor getColor() {
        return color;
    }

    public void setColor(CarColor color) {
        this.color = color;
    }

    public EngineType getEngine() {
        return engine;
    }

    public void setEngine(EngineType engine) {
        this.engine = engine;
    }

    public TransmissionType getTransmission() {
        return transmission;
    }

    public void setTransmission(TransmissionType transmission) {
        this.transmission = transmission;
    }

    public Set<CarEquipment> getEquipment() {
        return equipment;
    }

    public void setEquipment(Set<CarEquipment> equipment) {
        this.equipment = equipment;
    }

    public Set<UpholsteryMaterial> getUpholsteryMaterials() {
        return upholsteryMaterials;
    }

    public void setUpholsteryMaterials(Set<UpholsteryMaterial> upholsteryMaterials) {
        this.upholsteryMaterials = upholsteryMaterials;
    }

    public Map<String, String> getInteriorOptions() {
        return interiorOptions;
    }

    public void setInteriorOptions(Map<String, String> interiorOptions) {
        this.interiorOptions = interiorOptions;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
}
