package com.example.carconfigurator.ui;

/**
 * Holds the wizard state as the user progresses through configuration steps.
 * Passed by reference so all steps share the same object.
 */
public class ConfiguratorState {

    private com.example.carconfigurator.domain.CarModel carModel;
    private String variant = "Base";
    private String engineType = "Petrol";
    private String transmission = "Automatic";
    private com.example.carconfigurator.domain.CarColor color;
    private java.util.List<com.example.carconfigurator.domain.Equipment> selectedEquipment
            = new java.util.ArrayList<>();
    private java.util.Set<String> upholsteryOptions = new java.util.LinkedHashSet<>();
    private String interiorOptions = "";

    public com.example.carconfigurator.domain.CarModel getCarModel() { return carModel; }
    public void setCarModel(com.example.carconfigurator.domain.CarModel carModel) { this.carModel = carModel; }

    public String getVariant() { return variant; }
    public void setVariant(String variant) { this.variant = variant; }

    public String getEngineType() { return engineType; }
    public void setEngineType(String engineType) { this.engineType = engineType; }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }

    public com.example.carconfigurator.domain.CarColor getColor() { return color; }
    public void setColor(com.example.carconfigurator.domain.CarColor color) { this.color = color; }

    public java.util.List<com.example.carconfigurator.domain.Equipment> getSelectedEquipment() {
        return selectedEquipment;
    }
    public void setSelectedEquipment(java.util.List<com.example.carconfigurator.domain.Equipment> selectedEquipment) {
        this.selectedEquipment = selectedEquipment;
    }

    public java.util.Set<String> getUpholsteryOptions() { return upholsteryOptions; }
    public void setUpholsteryOptions(java.util.Set<String> upholsteryOptions) {
        this.upholsteryOptions = upholsteryOptions;
    }

    public String getInteriorOptions() { return interiorOptions; }
    public void setInteriorOptions(String interiorOptions) { this.interiorOptions = interiorOptions; }

    public boolean isComplete() {
        return carModel != null && variant != null && engineType != null
                && transmission != null && color != null;
    }
}
