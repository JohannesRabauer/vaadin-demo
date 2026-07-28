package com.example.carconfigurator.ui;

import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioGroupVariant;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.checkbox.CheckboxGroupVariant;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Route(value = "interior", layout = MainLayout.class)
@PageTitle("Interior | Car Configurator")
public class InteriorView extends VerticalLayout {

    private final WizardState wizardState;

    private RadioButtonGroup<String> upholsteryGroup;
    private MultiSelectComboBox<String> featuresCombo;
    private CheckboxGroup<String> seatingOptions;
    private CheckboxGroup<String> ambientOptions;
    private CheckboxGroup<String> storageOptions;

    @Autowired
    public InteriorView(WizardState wizardState) {
        this.wizardState = wizardState;
        buildUI();
        restoreFromState();
    }

    private void buildUI() {
        setSpacing(true);
        setPadding(true);
        setMaxWidth("900px");
        getStyle().set("margin", "0 auto");

        add(new WizardProgressBar(5));
        add(new H2("Step 5: Interior Configuration"));

        // Upholstery selection
        H3 upholsteryTitle = new H3("Upholstery Material");
        upholsteryGroup = new RadioButtonGroup<>();
        upholsteryGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL);
        upholsteryGroup.setItems(
            "Standard Fabric",
            "Sport Fabric with Leather Bolsters",
            "Full Leather",
            "Nappa Leather",
            "Alcantara / Leather Combination",
            "Vegan Leather (MicroFiber)"
        );
        upholsteryGroup.setValue("Standard Fabric");
        upholsteryGroup.addValueChangeListener(e -> wizardState.setUpholstery(e.getValue()));

        // Feature multi-select
        H3 featuresTitle = new H3("Additional Interior Features");
        featuresCombo = new MultiSelectComboBox<>("Select features");
        featuresCombo.setWidthFull();
        featuresCombo.setItems(
            "Heated Front Seats",
            "Heated Rear Seats",
            "Cooled / Ventilated Front Seats",
            "Memory Seat Package",
            "Massage Function",
            "Electric Seat Adjustment",
            "Sport Steering Wheel",
            "Leather Dashboard Trim",
            "Wood Inlays",
            "Carbon Fibre Inlays",
            "Aluminium Pedal Set",
            "Rear Privacy Glass"
        );
        featuresCombo.addValueChangeListener(e -> {
            List<String> current = wizardState.getInteriorOptions();
            current.removeIf(s -> featuresCombo.getGenericDataView().getItems().anyMatch(s::equals));
            current.addAll(e.getValue());
        });

        // Accordion for sub-options
        H3 subOptionsTitle = new H3("Detailed Sub-Options");
        Accordion accordion = buildAccordion();

        HorizontalLayout navButtons = buildNavButtons();

        add(upholsteryTitle, upholsteryGroup,
            featuresTitle, featuresCombo,
            subOptionsTitle, accordion,
            navButtons);
    }

    private Accordion buildAccordion() {
        Accordion accordion = new Accordion();

        // --- Seating ---
        seatingOptions = new CheckboxGroup<>();
        seatingOptions.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
        seatingOptions.setLabel("Seating Configuration");
        seatingOptions.setItems(
            "Sports bucket seats",
            "60/40 split rear bench",
            "Integrated child seat",
            "3-point rear centre seatbelt",
            "Rear seat centre armrest"
        );
        seatingOptions.addValueChangeListener(e -> syncInteriorOptions("seating", e.getValue()));
        AccordionPanel seatingPanel = accordion.add("Seating", seatingOptions);
        seatingPanel.getElement().getStyle().set("font-weight", "bold");

        // --- Ambient Lighting ---
        ambientOptions = new CheckboxGroup<>();
        ambientOptions.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
        ambientOptions.setLabel("Ambient & Lighting");
        ambientOptions.setItems(
            "64-colour ambient lighting",
            "Illuminated door sill plates",
            "Interior LED reading lights",
            "Mood lighting (footwell)"
        );
        ambientOptions.addValueChangeListener(e -> syncInteriorOptions("ambient", e.getValue()));
        accordion.add("Ambient & Lighting", ambientOptions);

        // --- Storage ---
        storageOptions = new CheckboxGroup<>();
        storageOptions.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
        storageOptions.setLabel("Storage & Convenience");
        storageOptions.setItems(
            "Centre console organiser",
            "Seat-back tablet holder",
            "Under-floor cargo tray",
            "Cargo net (boot)",
            "Ski bag through-loading"
        );
        storageOptions.addValueChangeListener(e -> syncInteriorOptions("storage", e.getValue()));
        accordion.add("Storage & Convenience", storageOptions);

        return accordion;
    }

    private void syncInteriorOptions(String prefix, Set<String> values) {
        List<String> options = wizardState.getInteriorOptions();
        options.removeIf(s -> s.startsWith(prefix + ":"));
        values.forEach(v -> options.add(prefix + ":" + v));
    }

    private void restoreFromState() {
        if (wizardState.getUpholstery() != null) {
            upholsteryGroup.setValue(wizardState.getUpholstery());
        }
        List<String> saved = wizardState.getInteriorOptions();
        if (saved != null && !saved.isEmpty()) {
            Set<String> features = new HashSet<>();
            Set<String> seating = new HashSet<>();
            Set<String> ambient = new HashSet<>();
            Set<String> storage = new HashSet<>();

            for (String opt : saved) {
                if (opt.startsWith("seating:")) seating.add(opt.substring(8));
                else if (opt.startsWith("ambient:")) ambient.add(opt.substring(8));
                else if (opt.startsWith("storage:")) storage.add(opt.substring(8));
                else features.add(opt);
            }

            featuresCombo.setValue(features);
            seatingOptions.setValue(seating);
            ambientOptions.setValue(ambient);
            storageOptions.setValue(storage);
        }
    }

    private HorizontalLayout buildNavButtons() {
        Button backBtn = new Button("← Back", e ->
            getUI().ifPresent(ui -> ui.navigate(EquipmentView.class)));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button nextBtn = new Button("Next: Summary →", e -> {
            if (!wizardState.isStep5Complete()) {
                Notification.show("Please select an upholstery option.", 3000, Notification.Position.MIDDLE);
                return;
            }
            getUI().ifPresent(ui -> ui.navigate(SummaryView.class));
        });
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        HorizontalLayout nav = new HorizontalLayout(backBtn, nextBtn);
        nav.setSpacing(true);
        nav.getStyle().set("margin-top", "var(--lumo-space-m)");
        return nav;
    }
}
