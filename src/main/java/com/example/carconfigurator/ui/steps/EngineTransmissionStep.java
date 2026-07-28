package com.example.carconfigurator.ui.steps;

import com.example.carconfigurator.ui.ConfiguratorState;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;

public class EngineTransmissionStep extends VerticalLayout {

    private final ConfiguratorState state;
    private final ComboBox<String> engineCombo;
    private final Select<String> transmissionSelect;

    public EngineTransmissionStep(ConfiguratorState state) {
        this.state = state;
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        add(new H3("Step 2 — Engine & Transmission"));
        add(new Paragraph("Choose the powertrain that fits your driving style."));

        engineCombo = new ComboBox<>("Engine Type");
        engineCombo.setItems("Petrol", "Diesel", "Hybrid", "Electric");
        engineCombo.setValue(state.getEngineType());
        engineCombo.setRequired(true);
        engineCombo.setAllowCustomValue(false);
        engineCombo.setWidth("300px");

        engineCombo.setItemLabelGenerator(engine -> switch (engine) {
            case "Petrol"   -> "Petrol — Standard combustion, +€0";
            case "Diesel"   -> "Diesel — Fuel-efficient, +€1,500";
            case "Hybrid"   -> "Hybrid — Combined electric/petrol, +€4,000";
            case "Electric" -> "Electric — Zero emissions, +€8,000";
            default         -> engine;
        });

        engineCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) state.setEngineType(e.getValue());
        });

        transmissionSelect = new Select<>();
        transmissionSelect.setLabel("Gearbox");
        transmissionSelect.setItems("Automatic", "Manual", "Dual-Clutch (DCT)", "Single-Speed EV");
        transmissionSelect.setValue(state.getTransmission());
        transmissionSelect.setWidth("300px");
        transmissionSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) state.setTransmission(e.getValue());
        });

        FormLayout form = new FormLayout(engineCombo, transmissionSelect);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        add(form);
    }

    public boolean isValid() {
        return state.getEngineType() != null && state.getTransmission() != null;
    }
}
