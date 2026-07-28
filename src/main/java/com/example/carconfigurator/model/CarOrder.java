package com.example.carconfigurator.model;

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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "car_model_id")
    private CarModel carModel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "variant_id")
    private Variant variant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "color_id")
    private CarColor color;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "engine_id")
    private Engine engine;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "transmission_id")
    private Transmission transmission;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "car_order_equipment",
        joinColumns = @JoinColumn(name = "order_id"),
        inverseJoinColumns = @JoinColumn(name = "equipment_id")
    )
    private List<Equipment> selectedEquipment = new ArrayList<>();

    @Column(nullable = false)
    private String upholstery;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_interior_options", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "option_value")
    private List<String> interiorOptions = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(nullable = false)
    private LocalDateTime orderedAt;

    @Column(nullable = false)
    private String orderStatus;

    @PrePersist
    protected void onCreate() {
        orderedAt = LocalDateTime.now();
        orderStatus = "CONFIRMED";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CarModel getCarModel() { return carModel; }
    public void setCarModel(CarModel carModel) { this.carModel = carModel; }
    public Variant getVariant() { return variant; }
    public void setVariant(Variant variant) { this.variant = variant; }
    public CarColor getColor() { return color; }
    public void setColor(CarColor color) { this.color = color; }
    public Engine getEngine() { return engine; }
    public void setEngine(Engine engine) { this.engine = engine; }
    public Transmission getTransmission() { return transmission; }
    public void setTransmission(Transmission transmission) { this.transmission = transmission; }
    public List<Equipment> getSelectedEquipment() { return selectedEquipment; }
    public void setSelectedEquipment(List<Equipment> selectedEquipment) { this.selectedEquipment = selectedEquipment; }
    public String getUpholstery() { return upholstery; }
    public void setUpholstery(String upholstery) { this.upholstery = upholstery; }
    public List<String> getInteriorOptions() { return interiorOptions; }
    public void setInteriorOptions(List<String> interiorOptions) { this.interiorOptions = interiorOptions; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public LocalDateTime getOrderedAt() { return orderedAt; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
}
