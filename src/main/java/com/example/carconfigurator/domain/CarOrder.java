package com.example.carconfigurator.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "car_order")
public class CarOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_model_id")
    private CarModel carModel;

    @Column(nullable = false)
    private String variant; // Base / Sport / Luxury

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_color_id")
    private CarColor color;

    @Column(nullable = false)
    private String engineType;

    @Column(nullable = false)
    private String transmission;

    @ManyToMany
    @JoinTable(
            name = "car_order_equipment",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id")
    )
    private List<Equipment> equipment = new ArrayList<>();

    @Column(nullable = false)
    private String upholstery;

    private String interiorOptions; // comma-separated sub-options

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(nullable = false)
    private LocalDateTime orderedAt;

    @Column(nullable = false)
    private String orderNumber;

    public CarOrder() {}

    // --- Getters & Setters ---

    public Long getId() { return id; }

    public CarModel getCarModel() { return carModel; }
    public void setCarModel(CarModel carModel) { this.carModel = carModel; }

    public String getVariant() { return variant; }
    public void setVariant(String variant) { this.variant = variant; }

    public CarColor getColor() { return color; }
    public void setColor(CarColor color) { this.color = color; }

    public String getEngineType() { return engineType; }
    public void setEngineType(String engineType) { this.engineType = engineType; }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }

    public List<Equipment> getEquipment() { return equipment; }
    public void setEquipment(List<Equipment> equipment) { this.equipment = equipment; }

    public String getUpholstery() { return upholstery; }
    public void setUpholstery(String upholstery) { this.upholstery = upholstery; }

    public String getInteriorOptions() { return interiorOptions; }
    public void setInteriorOptions(String interiorOptions) { this.interiorOptions = interiorOptions; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public LocalDateTime getOrderedAt() { return orderedAt; }
    public void setOrderedAt(LocalDateTime orderedAt) { this.orderedAt = orderedAt; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
}
