package com.example.carconfigurator.ui.wizard.steps;

import com.example.carconfigurator.domain.UpholsteryMaterial;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 5: choose upholstery material(s) and fine-tune interior sub-options
 * grouped by category in an accordion.
 */
public class InteriorStep extends AbstractWizardStep {

    private static final Map<String, List<String>> SUB_OPTIONS = new LinkedHashMap<>();

    static {
        SUB_OPTIONS.put("Seats", List.of("Standard Seats", "Sport Seats", "Massage Seats"));
        SUB_OPTIONS.put("Dashboard", List.of("Analog Cluster", "Digital Cluster", "Head-Up Cluster"));
        SUB_OPTIONS.put("Trim", List.of("Aluminum Trim", "Wood Trim", "Carbon Fiber Trim"));
        SUB_OPTIONS.put("Ambient Lighting", List.of("White", "Warm White", "Multicolor"));
    }

    private final MultiSelectComboBox<UpholsteryMaterial> upholsteryComboBox =
            new MultiSelectComboBox<>("Upholstery material");

    public InteriorStep(CarConfigurationState state) {
        super(state);

        H3 heading = new H3("Interior");
        Paragraph info = new Paragraph("Select the upholstery and fine-tune each interior category below.");

        upholsteryComboBox.setItems(UpholsteryMaterial.values());
        upholsteryComboBox.setItemLabelGenerator(UpholsteryMaterial::getLabel);
        upholsteryComboBox.setWidth("100%");
        upholsteryComboBox.addValueChangeListener(e -> {
            state.getUpholsteryMaterials().clear();
            state.getUpholsteryMaterials().addAll(e.getValue());
        });

        Accordion accordion = new Accordion();
        accordion.setWidthFull();
        for (Map.Entry<String, List<String>> entry : SUB_OPTIONS.entrySet()) {
            String category = entry.getKey();
            RadioButtonGroup<String> group = new RadioButtonGroup<>();
            group.setItems(entry.getValue());
            group.setValue(entry.getValue().get(0));
            state.getInteriorOptions().putIfAbsent(category, entry.getValue().get(0));
            group.addValueChangeListener(e -> state.getInteriorOptions().put(category, e.getValue()));

            VerticalLayout panelContent = new VerticalLayout(group);
            panelContent.setPadding(false);
            AccordionPanel panel = accordion.add(category, panelContent);
            panel.addThemeVariants(com.vaadin.flow.component.details.DetailsVariant.FILLED);
        }

        add(heading, info, upholsteryComboBox, accordion);
    }

    @Override
    public String getStepTitle() {
        return "Interior";
    }

    @Override
    public void onEnter() {
        upholsteryComboBox.setValue(state.getUpholsteryMaterials());
    }
}
