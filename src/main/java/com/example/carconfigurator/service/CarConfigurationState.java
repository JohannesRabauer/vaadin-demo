package com.example.carconfigurator.service;

import com.example.carconfigurator.domain.CarColor;
import com.example.carconfigurator.domain.CarEquipment;
import com.example.carconfigurator.domain.CarModel;
import com.example.carconfigurator.domain.EngineType;
import com.example.carconfigurator.domain.TransmissionType;
import com.example.carconfigurator.domain.UpholsteryMaterial;
import com.example.carconfigurator.domain.VariantTier;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Holds the in-progress state of the car configuration wizard for the
 * current UI (browser tab). Scoped per UI so that concurrent users/tabs
 * don't interfere with each other.
 */
@Component
@UIScope
public class CarConfigurationState implements Serializable {

    private CarModel model;
    private VariantTier variant = VariantTier.BASE;
    private EngineType engine = EngineType.PETROL;
    private TransmissionType transmission = TransmissionType.MANUAL;
    private CarColor color;
    private final Set<CarEquipment> selectedEquipment = new LinkedHashSet<>();
    private final Set<UpholsteryMaterial> upholsteryMaterials = new LinkedHashSet<>();
    private final Map<String, String> interiorOptions = new LinkedHashMap<>();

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

    public CarColor getColor() {
        return color;
    }

    public void setColor(CarColor color) {
        this.color = color;
    }

    public Set<CarEquipment> getSelectedEquipment() {
        return selectedEquipment;
    }

    public Set<UpholsteryMaterial> getUpholsteryMaterials() {
        return upholsteryMaterials;
    }

    public Map<String, String> getInteriorOptions() {
        return interiorOptions;
    }

    public BigDecimal computeTotalPrice() {
        BigDecimal total = model != null ? model.getBasePrice() : BigDecimal.ZERO;
        total = total.add(variant.getPriceDelta());
        total = total.add(engine.getPriceDelta());
        total = total.add(transmission.getPriceDelta());
        if (color != null && color.getPriceDelta() != null) {
            total = total.add(color.getPriceDelta());
        }
        for (CarEquipment equipment : selectedEquipment) {
            total = total.add(equipment.getPriceDelta());
        }
        for (UpholsteryMaterial material : upholsteryMaterials) {
            total = total.add(material.getPriceDelta());
        }
        return total;
    }

    /** Resets the wizard state so a new configuration can be started. */
    public void reset() {
        model = null;
        variant = VariantTier.BASE;
        engine = EngineType.PETROL;
        transmission = TransmissionType.MANUAL;
        color = null;
        selectedEquipment.clear();
        upholsteryMaterials.clear();
        interiorOptions.clear();
    }
}
