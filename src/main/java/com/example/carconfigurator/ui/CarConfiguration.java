package com.example.carconfigurator.ui;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.example.carconfigurator.entity.CarModel;
import com.example.carconfigurator.entity.ColorOption;
import com.example.carconfigurator.entity.EngineType;
import com.example.carconfigurator.entity.Equipment;
import com.example.carconfigurator.entity.TransmissionType;
import com.example.carconfigurator.entity.VariantTier;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Component;

/**
 * UI-scoped bean holding the in-progress car configuration selected across the wizard steps.
 * A new instance is created per Vaadin UI (browser tab), so concurrent users/tabs don't
 * interfere with each other's in-progress configuration.
 */
@Component
@UIScope
public class CarConfiguration {

    private CarModel model;
    private VariantTier variant = VariantTier.BASE;
    private EngineType engine = EngineType.PETROL;
    private TransmissionType transmission = TransmissionType.AUTOMATIC;
    private ColorOption color;
    private final Set<Equipment> selectedEquipment = new HashSet<>();
    private final Set<String> upholsteryOptions = new HashSet<>();
    private final Map<String, String> interiorDetails = new HashMap<>();
    private String customerName = "";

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

    public ColorOption getColor() {
        return color;
    }

    public void setColor(ColorOption color) {
        this.color = color;
    }

    public Set<Equipment> getSelectedEquipment() {
        return selectedEquipment;
    }

    public Set<String> getUpholsteryOptions() {
        return upholsteryOptions;
    }

    public Map<String, String> getInteriorDetails() {
        return interiorDetails;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Whether the minimum required selections (model, color) have been made.
     */
    public boolean isModelSelected() {
        return model != null;
    }

    /**
     * Computes the total price of the current configuration: base model price + variant
     * premium + engine premium + transmission premium + sum of selected equipment.
     */
    public BigDecimal getTotalPrice() {
        BigDecimal total = model != null ? model.getBasePrice() : BigDecimal.ZERO;
        if (variant != null) {
            total = total.add(variant.getPriceDelta());
        }
        if (engine != null) {
            total = total.add(engine.getPriceDelta());
        }
        if (transmission != null) {
            total = total.add(transmission.getPriceDelta());
        }
        for (Equipment e : selectedEquipment) {
            total = total.add(e.getPriceDelta());
        }
        return total;
    }

    public void reset() {
        model = null;
        variant = VariantTier.BASE;
        engine = EngineType.PETROL;
        transmission = TransmissionType.AUTOMATIC;
        color = null;
        selectedEquipment.clear();
        upholsteryOptions.clear();
        interiorDetails.clear();
        customerName = "";
    }
}
