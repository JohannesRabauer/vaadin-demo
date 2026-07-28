package com.example.carconfigurator.ui;

import com.example.carconfigurator.model.CarModel;
import com.example.carconfigurator.model.Variant;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioGroupVariant;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Model & Variant | Car Configurator")
public class ModelVariantView extends VerticalLayout {

    private final CarConfiguratorService service;
    private final WizardState wizardState;

    private Grid<CarModel> modelGrid;
    private RadioButtonGroup<Variant> variantGroup;
    private Span selectedInfoLabel;

    @Autowired
    public ModelVariantView(CarConfiguratorService service, WizardState wizardState) {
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

        add(new WizardProgressBar(1));
        add(new H2("Step 1: Choose Your Model & Variant"));

        // --- Model Grid ---
        H3 modelTitle = new H3("Select Base Model");
        modelGrid = new Grid<>(CarModel.class, false);
        modelGrid.addColumn(m -> m.getManufacturer() + " " + m.getName()).setHeader("Model").setFlexGrow(1);
        modelGrid.addColumn(CarModel::getSegment).setHeader("Segment").setAutoWidth(true);
        modelGrid.addColumn(m -> formatPrice(m.getBasePrice())).setHeader("Starting Price").setAutoWidth(true);
        modelGrid.addColumn(CarModel::getDescription).setHeader("Description").setFlexGrow(2);
        modelGrid.setHeight("220px");
        modelGrid.setItems(service.getAllModels());
        modelGrid.addSelectionListener(event -> {
            event.getFirstSelectedItem().ifPresent(this::onModelSelected);
        });

        // --- Variant Radio Group ---
        H3 variantTitle = new H3("Select Variant Tier");
        variantGroup = new RadioButtonGroup<>();
        variantGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL);
        variantGroup.setLabel("Variant");
        variantGroup.setItemLabelGenerator(v -> v.getTier() + " — +" + formatPrice(v.getPriceDelta())
                + " | " + v.getFeatures());
        variantGroup.setEnabled(false);
        variantGroup.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                wizardState.setSelectedVariant(e.getValue());
                updateInfoLabel();
            }
        });

        selectedInfoLabel = new Span();
        selectedInfoLabel.getStyle()
            .set("color", "var(--lumo-secondary-text-color)")
            .set("font-size", "var(--lumo-font-size-s)");

        Button nextBtn = new Button("Next: Engine & Transmission →", e -> {
            if (!wizardState.isStep1Complete()) {
                Notification.show("Please select a model and variant to continue.",
                        3000, Notification.Position.MIDDLE);
                return;
            }
            getUI().ifPresent(ui -> ui.navigate(EngineTransmissionView.class));
        });
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        nextBtn.getStyle().set("margin-top", "var(--lumo-space-m)");

        add(modelTitle, modelGrid, variantTitle, variantGroup, selectedInfoLabel, nextBtn);
    }

    private void onModelSelected(CarModel model) {
        wizardState.setSelectedModel(model);
        wizardState.setSelectedVariant(null);
        variantGroup.setValue(null);

        List<Variant> variants = service.getVariantsForModel(model);
        variantGroup.setItems(variants);
        variantGroup.setEnabled(true);
        updateInfoLabel();
    }

    private void updateInfoLabel() {
        CarModel m = wizardState.getSelectedModel();
        Variant v = wizardState.getSelectedVariant();
        if (m != null && v != null) {
            selectedInfoLabel.setText("Selected: " + m.getManufacturer() + " " + m.getName()
                    + " " + v.getTier() + " — Base: " + formatPrice(m.getBasePrice())
                    + " + " + formatPrice(v.getPriceDelta()));
        } else if (m != null) {
            selectedInfoLabel.setText("Selected model: " + m.getManufacturer() + " " + m.getName()
                    + " — please choose a variant.");
        } else {
            selectedInfoLabel.setText("");
        }
    }

    private void restoreFromState() {
        if (wizardState.getSelectedModel() != null) {
            modelGrid.select(wizardState.getSelectedModel());
            List<Variant> variants = service.getVariantsForModel(wizardState.getSelectedModel());
            variantGroup.setItems(variants);
            variantGroup.setEnabled(true);
            if (wizardState.getSelectedVariant() != null) {
                variantGroup.setValue(wizardState.getSelectedVariant());
            }
            updateInfoLabel();
        }
    }

    private String formatPrice(java.math.BigDecimal price) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price);
    }
}
