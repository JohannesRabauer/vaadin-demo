package com.example.carconfigurator.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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

/**
 * A finalized customer order for a fully configured car.
 */
@Entity
public class CarOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    private CarModel model;

    @Enumerated(EnumType.STRING)
    private VariantTier variant;

    @ManyToOne(fetch = FetchType.EAGER)
    private ColorOption color;

    @Enumerated(EnumType.STRING)
    private EngineType engine;

    @Enumerated(EnumType.STRING)
    private TransmissionType transmission;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "car_order_equipment",
            joinColumns = @JoinColumn(name = "car_order_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id"))
    private Set<Equipment> equipmentItems = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "car_order_upholstery", joinColumns = @JoinColumn(name = "car_order_id"))
    @Column(name = "upholstery")
    private Set<String> upholsteryOptions = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "car_order_interior_details", joinColumns = @JoinColumn(name = "car_order_id"))
    @Column(name = "detail_value")
    @jakarta.persistence.MapKeyColumn(name = "detail_key")
    private Map<String, String> interiorDetails = new HashMap<>();

    private BigDecimal totalPrice;

    private LocalDateTime orderDate;

    private String customerName;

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

    public ColorOption getColor() {
        return color;
    }

    public void setColor(ColorOption color) {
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

    public Set<Equipment> getEquipmentItems() {
        return equipmentItems;
    }

    public void setEquipmentItems(Set<Equipment> equipmentItems) {
        this.equipmentItems = equipmentItems;
    }

    public Set<String> getUpholsteryOptions() {
        return upholsteryOptions;
    }

    public void setUpholsteryOptions(Set<String> upholsteryOptions) {
        this.upholsteryOptions = upholsteryOptions;
    }

    public Map<String, String> getInteriorDetails() {
        return interiorDetails;
    }

    public void setInteriorDetails(Map<String, String> interiorDetails) {
        this.interiorDetails = interiorDetails;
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}
