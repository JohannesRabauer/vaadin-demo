package com.example.carconfigurator.ui;

import com.example.carconfigurator.model.Engine;
import com.example.carconfigurator.model.Transmission;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Route(value = "engine", layout = MainLayout.class)
@PageTitle("Engine & Transmission | Car Configurator")
public class EngineTransmissionView extends VerticalLayout {

    private final CarConfiguratorService service;
    private final WizardState wizardState;

    private ComboBox<String> fuelTypeCombo;
    private ComboBox<Engine> engineCombo;
    private Select<Transmission> transmissionSelect;
    private Span engineDetailsLabel;
    private Span priceSummaryLabel;

    @Autowired
    public EngineTransmissionView(CarConfiguratorService service, WizardState wizardState) {
        this.service = service;
        this.wizardState = wizardState;
        buildUI();
        restoreFromState();
    }

    private void buildUI() {
        setSpacing(true);
        setPadding(true);
        setMaxWidth("900px");
        getStyle().set("margin", "0 auto");

        add(new WizardProgressBar(2));
        add(new H2("Step 2: Engine & Transmission"));

        // Fuel type filter
        fuelTypeCombo = new ComboBox<>("Fuel Type");
        fuelTypeCombo.setItems("All", "Petrol", "Diesel", "Electric", "Hybrid");
        fuelTypeCombo.setValue("All");
        fuelTypeCombo.setWidth("200px");
        fuelTypeCombo.addValueChangeListener(e -> refreshEngineList(e.getValue()));

        // Engine ComboBox
        engineCombo = new ComboBox<>("Engine");
        engineCombo.setWidth("400px");
        engineCombo.setItemLabelGenerator(eng ->
            eng.getName() + " — " + eng.getPowerHp() + " hp — +"
            + formatPrice(eng.getPriceDelta()));
        engineCombo.addValueChangeListener(e -> {
            wizardState.setSelectedEngine(e.getValue());
            updateEngineDetails();
            updatePriceSummary();
        });

        engineDetailsLabel = new Span();
        engineDetailsLabel.getStyle()
            .set("font-size", "var(--lumo-font-size-s)")
            .set("color", "var(--lumo-secondary-text-color)");

        // Transmission Select
        transmissionSelect = new Select<>();
        transmissionSelect.setLabel("Gearbox");
        transmissionSelect.setWidth("300px");
        transmissionSelect.setItems(service.getAllTransmissions());
        transmissionSelect.setItemLabelGenerator(t ->
            t.getName() + " — +" + formatPrice(t.getPriceDelta()));
        transmissionSelect.addValueChangeListener(e -> {
            wizardState.setSelectedTransmission(e.getValue());
            updatePriceSummary();
        });

        priceSummaryLabel = new Span();
        priceSummaryLabel.getStyle()
            .set("font-weight", "bold")
            .set("font-size", "var(--lumo-font-size-m)");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("500px", 2));
        form.add(fuelTypeCombo, engineCombo, transmissionSelect);

        HorizontalLayout navButtons = buildNavButtons();

        add(new H3("Engine Configuration"), form, engineDetailsLabel,
            new H3("Transmission"), transmissionSelect,
            priceSummaryLabel, navButtons);

        refreshEngineList("All");
    }

    private void refreshEngineList(String fuelType) {
        List<Engine> engines = service.getAllEngines();
        if (fuelType != null && !fuelType.equals("All")) {
            engines = engines.stream()
                .filter(e -> e.getFuelType().equalsIgnoreCase(fuelType))
                .collect(Collectors.toList());
        }
        Engine current = engineCombo.getValue();
        engineCombo.setItems(engines);
        if (current != null && engines.contains(current)) {
            engineCombo.setValue(current);
        }
    }

    private void updateEngineDetails() {
        Engine e = wizardState.getSelectedEngine();
        if (e != null) {
            engineDetailsLabel.setText("Fuel: " + e.getFuelType()
                    + " | Power: " + e.getPowerHp() + " hp"
                    + " | Displacement: " + e.getDisplacement());
        } else {
            engineDetailsLabel.setText("");
        }
    }

    private void updatePriceSummary() {
        Engine e = wizardState.getSelectedEngine();
        Transmission t = wizardState.getSelectedTransmission();
        if (e != null && t != null) {
            java.math.BigDecimal total = e.getPriceDelta().add(t.getPriceDelta());
            priceSummaryLabel.setText("Engine + Transmission options add: +" + formatPrice(total));
        } else {
            priceSummaryLabel.setText("");
        }
    }

    private void restoreFromState() {
        if (wizardState.getSelectedEngine() != null) {
            engineCombo.setValue(wizardState.getSelectedEngine());
        }
        if (wizardState.getSelectedTransmission() != null) {
            transmissionSelect.setValue(wizardState.getSelectedTransmission());
        }
        updateEngineDetails();
        updatePriceSummary();
    }

    private HorizontalLayout buildNavButtons() {
        Button backBtn = new Button("← Back", e ->
            getUI().ifPresent(ui -> ui.navigate(ModelVariantView.class)));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button nextBtn = new Button("Next: Color →", e -> {
            if (!wizardState.isStep2Complete()) {
                Notification.show("Please select an engine and transmission.", 3000, Notification.Position.MIDDLE);
                return;
            }
            getUI().ifPresent(ui -> ui.navigate(ColorPickerView.class));
        });
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        HorizontalLayout nav = new HorizontalLayout(backBtn, nextBtn);
        nav.setSpacing(true);
        nav.getStyle().set("margin-top", "var(--lumo-space-m)");
        return nav;
    }

    private String formatPrice(java.math.BigDecimal price) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price);
    }
}
