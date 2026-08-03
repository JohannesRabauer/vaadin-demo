package com.example.carconfigurator.ui.wizard.steps;

import com.example.carconfigurator.domain.EngineType;
import com.example.carconfigurator.domain.TransmissionType;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;

/**
 * Step 2: choose the engine type and transmission/gearbox.
 */
public class EngineTransmissionStep extends AbstractWizardStep {

    private final ComboBox<EngineType> engineComboBox = new ComboBox<>("Engine type");
    private final Select<TransmissionType> transmissionSelect = new Select<>();

    public EngineTransmissionStep(CarConfigurationState state) {
        super(state);

        H3 heading = new H3("Powertrain");
        Paragraph info = new Paragraph("Pick the engine and transmission for your car.");

        engineComboBox.setItems(EngineType.values());
        engineComboBox.setItemLabelGenerator(EngineType::getLabel);
        engineComboBox.setValue(state.getEngine());
        engineComboBox.addValueChangeListener(e ->
                state.setEngine(e.getValue() != null ? e.getValue() : EngineType.PETROL));

        transmissionSelect.setLabel("Transmission");
        transmissionSelect.setItems(TransmissionType.values());
        transmissionSelect.setItemLabelGenerator(TransmissionType::getLabel);
        transmissionSelect.setValue(state.getTransmission());
        transmissionSelect.addValueChangeListener(e ->
                state.setTransmission(e.getValue() != null ? e.getValue() : TransmissionType.MANUAL));

        FormLayout form = new FormLayout(engineComboBox, transmissionSelect);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2));

        add(heading, info, form);
    }

    @Override
    public String getStepTitle() {
        return "Engine & Transmission";
    }

    @Override
    public void onEnter() {
        engineComboBox.setValue(state.getEngine());
        transmissionSelect.setValue(state.getTransmission());
    }
}
