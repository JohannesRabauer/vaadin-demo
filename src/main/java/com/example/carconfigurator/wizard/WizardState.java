package com.example.carconfigurator.wizard;

import com.example.carconfigurator.model.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class WizardState implements Serializable {

    // Step 1
    private CarModel selectedModel;
    private Variant selectedVariant;

    // Step 2
    private Engine selectedEngine;
    private Transmission selectedTransmission;

    // Step 3
    private CarColor selectedColor;

    // Step 4
    private List<Equipment> selectedEquipment = new ArrayList<>();

    // Step 5
    private String upholstery = "Standard Fabric";
    private List<String> interiorOptions = new ArrayList<>();

    // Computed
    private BigDecimal totalPrice = BigDecimal.ZERO;

    // --- Getters ---
    public CarModel getSelectedModel() { return selectedModel; }
    public Variant getSelectedVariant() { return selectedVariant; }
    public Engine getSelectedEngine() { return selectedEngine; }
    public Transmission getSelectedTransmission() { return selectedTransmission; }
    public CarColor getSelectedColor() { return selectedColor; }
    public List<Equipment> getSelectedEquipment() { return selectedEquipment; }
    public String getUpholstery() { return upholstery; }
    public List<String> getInteriorOptions() { return interiorOptions; }
    public BigDecimal getTotalPrice() { return totalPrice; }

    // --- Setters ---
    public void setSelectedModel(CarModel selectedModel) { this.selectedModel = selectedModel; }
    public void setSelectedVariant(Variant selectedVariant) { this.selectedVariant = selectedVariant; }
    public void setSelectedEngine(Engine selectedEngine) { this.selectedEngine = selectedEngine; }
    public void setSelectedTransmission(Transmission selectedTransmission) { this.selectedTransmission = selectedTransmission; }
    public void setSelectedColor(CarColor selectedColor) { this.selectedColor = selectedColor; }
    public void setSelectedEquipment(List<Equipment> selectedEquipment) { this.selectedEquipment = selectedEquipment; }
    public void setUpholstery(String upholstery) { this.upholstery = upholstery; }
    public void setInteriorOptions(List<String> interiorOptions) { this.interiorOptions = interiorOptions; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    // --- Completeness checks ---
    public boolean isStep1Complete() { return selectedModel != null && selectedVariant != null; }
    public boolean isStep2Complete() { return selectedEngine != null && selectedTransmission != null; }
    public boolean isStep3Complete() { return selectedColor != null; }
    public boolean isStep4Complete() { return true; }
    public boolean isStep5Complete() { return upholstery != null && !upholstery.isBlank(); }

    public void reset() {
        selectedModel = null;
        selectedVariant = null;
        selectedEngine = null;
        selectedTransmission = null;
        selectedColor = null;
        selectedEquipment = new ArrayList<>();
        upholstery = "Standard Fabric";
        interiorOptions = new ArrayList<>();
        totalPrice = BigDecimal.ZERO;
    }
}
