package com.example.carconfigurator.ui.steps;

import com.example.carconfigurator.ui.ConfiguratorState;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioGroupVariant;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class InteriorStep extends VerticalLayout {

    private final ConfiguratorState state;
    private final MultiSelectComboBox<String> upholsteryBox;

    // Interior sub-options stored per category
    private final RadioButtonGroup<String> seatHeatingGroup;
    private final RadioButtonGroup<String> ambientLightGroup;
    private final RadioButtonGroup<String> dashboardGroup;

    public InteriorStep(ConfiguratorState state) {
        this.state = state;
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        add(new H3("Step 5 — Interior Configuration"));
        add(new Paragraph("Choose upholstery materials and configure interior sub-options."));

        // --- Upholstery MultiSelectComboBox ---
        upholsteryBox = new MultiSelectComboBox<>("Upholstery");
        upholsteryBox.setItems(
                "Black Leather", "Beige Leather", "Dark Brown Nappa Leather",
                "Alcantara Sport", "Vegan Microfibre", "Two-Tone Pearl White"
        );
        upholsteryBox.setWidth("400px");
        upholsteryBox.setPlaceholder("Select one or more materials…");
        upholsteryBox.setValue(state.getUpholsteryOptions());
        upholsteryBox.addValueChangeListener(e -> state.setUpholsteryOptions(new LinkedHashSet<>(e.getValue())));

        add(upholsteryBox);
        add(new Span(" "));

        // --- Interior sub-options Accordion ---
        Accordion accordion = new Accordion();

        // Panel 1: Seat Heating
        seatHeatingGroup = new RadioButtonGroup<>();
        seatHeatingGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL);
        seatHeatingGroup.setLabel("Seat Heating Level");
        seatHeatingGroup.setItems("None", "Front Seats Only", "Front + Rear Seats");
        seatHeatingGroup.setValue("None");

        AccordionPanel heatPanel = accordion.add("Seat Heating", createPanelContent(seatHeatingGroup));
        heatPanel.addOpenedChangeListener(e -> syncSubOptions());

        // Panel 2: Ambient Lighting
        ambientLightGroup = new RadioButtonGroup<>();
        ambientLightGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL);
        ambientLightGroup.setLabel("Ambient Lighting Colour");
        ambientLightGroup.setItems("None", "White", "Blue", "Multicolor RGB");
        ambientLightGroup.setValue("None");

        AccordionPanel lightPanel = accordion.add("Ambient Lighting", createPanelContent(ambientLightGroup));
        lightPanel.addOpenedChangeListener(e -> syncSubOptions());

        // Panel 3: Dashboard
        dashboardGroup = new RadioButtonGroup<>();
        dashboardGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL);
        dashboardGroup.setLabel("Dashboard Trim");
        dashboardGroup.setItems("Piano Black", "Brushed Aluminium", "Carbon Fibre", "Walnut Wood");
        dashboardGroup.setValue("Piano Black");

        AccordionPanel dashPanel = accordion.add("Dashboard Trim", createPanelContent(dashboardGroup));
        dashPanel.addOpenedChangeListener(e -> syncSubOptions());

        // Restore previously saved sub-options
        String saved = state.getInteriorOptions();
        if (saved != null && !saved.isBlank()) {
            String[] parts = saved.split(";");
            if (parts.length > 0 && !parts[0].isBlank()) seatHeatingGroup.setValue(parts[0]);
            if (parts.length > 1 && !parts[1].isBlank()) ambientLightGroup.setValue(parts[1]);
            if (parts.length > 2 && !parts[2].isBlank()) dashboardGroup.setValue(parts[2]);
        }

        // Sync on radio change
        seatHeatingGroup.addValueChangeListener(e -> syncSubOptions());
        ambientLightGroup.addValueChangeListener(e -> syncSubOptions());
        dashboardGroup.addValueChangeListener(e -> syncSubOptions());

        // Initial sync
        syncSubOptions();

        accordion.setWidthFull();
        add(accordion);
    }

    private VerticalLayout createPanelContent(RadioButtonGroup<String> group) {
        VerticalLayout content = new VerticalLayout(group);
        content.setPadding(true);
        content.setSpacing(false);
        return content;
    }

    private void syncSubOptions() {
        String opts = seatHeatingGroup.getValue()
                + ";" + ambientLightGroup.getValue()
                + ";" + dashboardGroup.getValue();
        state.setInteriorOptions(opts);
    }

    public boolean isValid() {
        return !state.getUpholsteryOptions().isEmpty();
    }
}
