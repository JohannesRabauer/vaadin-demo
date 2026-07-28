package com.example.carconfigurator.ui;

import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.ui.steps.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.util.ArrayList;
import java.util.List;

@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "configurator", layout = MainLayout.class)
@PageTitle("Car Configurator")
public class ConfiguratorWizardView extends VerticalLayout {

    private static final String[] STEP_LABELS = {
            "Model & Variant",
            "Engine & Gearbox",
            "Color",
            "Equipment",
            "Interior",
            "Summary & Order"
    };

    private final CarConfiguratorService service;
    private final ConfiguratorState state = new ConfiguratorState();

    private int currentStep = 0;
    private final List<Div> stepIndicators = new ArrayList<>();

    // Progress bar
    private final ProgressBar progressBar = new ProgressBar();
    private final Span progressLabel = new Span();

    // Step content host
    private final VerticalLayout stepContent = new VerticalLayout();

    // Navigation buttons
    private final Button backBtn = new Button("← Back");
    private final Button nextBtn = new Button("Next →");

    // The lazily-built step instances (rebuilt each time they are shown
    // so they reflect the current state)
    private ModelVariantStep modelVariantStep;
    private EngineTransmissionStep engineTransmissionStep;
    private ColorStep colorStep;
    private EquipmentStep equipmentStep;
    private InteriorStep interiorStep;
    private SummaryOrderStep summaryOrderStep;

    public ConfiguratorWizardView(CarConfiguratorService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("Configure Your Dream Car"));

        // Progress indicator strip
        add(buildStepIndicatorStrip());

        // Progress bar
        progressBar.setMin(0);
        progressBar.setMax(STEP_LABELS.length);
        progressBar.setValue(1);
        progressBar.setWidth("100%");
        progressLabel.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)");
        updateProgress();

        VerticalLayout progressArea = new VerticalLayout(progressLabel, progressBar);
        progressArea.setPadding(false);
        progressArea.setSpacing(false);
        progressArea.setWidthFull();
        add(progressArea);

        // Step content area
        stepContent.setSizeFull();
        stepContent.setPadding(false);
        stepContent.setSpacing(false);
        Scroller scroller = new Scroller(stepContent);
        scroller.setScrollDirection(Scroller.ScrollDirection.VERTICAL);
        scroller.setWidthFull();
        scroller.getStyle().set("flex-grow", "1");
        addAndExpand(scroller);

        // Navigation buttons
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        backBtn.addClickListener(e -> navigateBack());
        nextBtn.addClickListener(e -> navigateForward());

        HorizontalLayout navBar = new HorizontalLayout(backBtn, nextBtn);
        navBar.setWidthFull();
        navBar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        navBar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        add(navBar);

        showStep(0);
    }

    private HorizontalLayout buildStepIndicatorStrip() {
        HorizontalLayout strip = new HorizontalLayout();
        strip.setWidthFull();
        strip.setSpacing(false);
        strip.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        for (int i = 0; i < STEP_LABELS.length; i++) {
            final int stepIndex = i;

            Div number = new Div();
            number.getStyle()
                    .set("width", "28px")
                    .set("height", "28px")
                    .set("border-radius", "50%")
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("justify-content", "center")
                    .set("font-size", "var(--lumo-font-size-s)")
                    .set("font-weight", "600")
                    .set("flex-shrink", "0");
            number.setText(String.valueOf(i + 1));

            Span label = new Span(STEP_LABELS[i]);
            label.getStyle()
                    .set("font-size", "var(--lumo-font-size-xs)")
                    .set("margin-left", "6px")
                    .set("white-space", "nowrap");

            Div stepChip = new Div(number, label);
            stepChip.getStyle()
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("padding", "4px 10px")
                    .set("border-radius", "16px")
                    .set("cursor", "default");

            stepIndicators.add(stepChip);

            // Connector line between steps
            if (i < STEP_LABELS.length - 1) {
                Div connector = new Div();
                connector.getStyle()
                        .set("flex-grow", "1")
                        .set("height", "2px")
                        .set("background", "var(--lumo-contrast-20pct)")
                        .set("min-width", "8px");
                strip.add(stepChip, connector);
            } else {
                strip.add(stepChip);
            }
        }
        return strip;
    }

    private void showStep(int index) {
        currentStep = index;
        stepContent.removeAll();

        switch (index) {
            case 0 -> {
                modelVariantStep = new ModelVariantStep(service, state);
                stepContent.add(modelVariantStep);
            }
            case 1 -> {
                engineTransmissionStep = new EngineTransmissionStep(state);
                stepContent.add(engineTransmissionStep);
            }
            case 2 -> {
                colorStep = new ColorStep(service, state);
                stepContent.add(colorStep);
            }
            case 3 -> {
                equipmentStep = new EquipmentStep(service, state);
                stepContent.add(equipmentStep);
            }
            case 4 -> {
                interiorStep = new InteriorStep(state);
                stepContent.add(interiorStep);
            }
            case 5 -> {
                summaryOrderStep = new SummaryOrderStep(service, state, this::onOrderSuccess);
                stepContent.add(summaryOrderStep);
            }
        }

        updateProgress();
        updateStepIndicators();
        updateNavButtons();
    }

    private void navigateForward() {
        if (!validateCurrentStep()) return;
        if (currentStep < STEP_LABELS.length - 1) {
            showStep(currentStep + 1);
        }
    }

    private void navigateBack() {
        if (currentStep > 0) {
            showStep(currentStep - 1);
        }
    }

    private boolean validateCurrentStep() {
        boolean valid = switch (currentStep) {
            case 0 -> modelVariantStep != null && modelVariantStep.isValid();
            case 1 -> engineTransmissionStep != null && engineTransmissionStep.isValid();
            case 2 -> colorStep != null && colorStep.isValid();
            case 3 -> equipmentStep != null && equipmentStep.isValid();
            case 4 -> interiorStep != null && interiorStep.isValid();
            default -> true;
        };
        if (!valid) {
            Notification warn = new Notification("Please complete the required fields before continuing.", 3000,
                    Notification.Position.MIDDLE);
            warn.addThemeVariants(NotificationVariant.LUMO_WARNING);
            warn.open();
        }
        return valid;
    }

    private void updateProgress() {
        progressBar.setValue(currentStep + 1);
        progressLabel.setText("Step " + (currentStep + 1) + " of " + STEP_LABELS.length
                + " — " + STEP_LABELS[currentStep]);
    }

    private void updateStepIndicators() {
        for (int i = 0; i < stepIndicators.size(); i++) {
            Div chip = stepIndicators.get(i);
            if (i < currentStep) {
                // Completed
                chip.getStyle()
                        .set("background", "var(--lumo-success-color-10pct)")
                        .set("color", "var(--lumo-success-text-color)");
            } else if (i == currentStep) {
                // Active
                chip.getStyle()
                        .set("background", "var(--lumo-primary-color)")
                        .set("color", "var(--lumo-primary-contrast-color)");
            } else {
                // Future
                chip.getStyle()
                        .set("background", "var(--lumo-contrast-5pct)")
                        .set("color", "var(--lumo-secondary-text-color)");
            }
        }
    }

    private void updateNavButtons() {
        backBtn.setVisible(currentStep > 0);
        if (currentStep == STEP_LABELS.length - 1) {
            nextBtn.setVisible(false);
        } else {
            nextBtn.setVisible(true);
            nextBtn.setText(currentStep == STEP_LABELS.length - 2 ? "Review →" : "Next →");
        }
    }

    private void onOrderSuccess() {
        // Reset wizard after order is placed
        showStep(0);
        state.setCarModel(null);
        state.setVariant("Base");
        state.setEngineType("Petrol");
        state.setTransmission("Automatic");
        state.setColor(null);
        state.getSelectedEquipment().clear();
        state.getUpholsteryOptions().clear();
        state.setInteriorOptions("");
    }
}
