package com.example.carconfigurator.ui;

import com.example.carconfigurator.domain.CarOrder;
import com.example.carconfigurator.repository.CarColorRepository;
import com.example.carconfigurator.repository.CarEquipmentRepository;
import com.example.carconfigurator.repository.CarModelRepository;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.service.CarOrderService;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.example.carconfigurator.ui.wizard.steps.ColorStep;
import com.example.carconfigurator.ui.wizard.steps.EngineTransmissionStep;
import com.example.carconfigurator.ui.wizard.steps.EquipmentStep;
import com.example.carconfigurator.ui.wizard.steps.InteriorStep;
import com.example.carconfigurator.ui.wizard.steps.ModelVariantStep;
import com.example.carconfigurator.ui.wizard.steps.SummaryStep;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/**
 * The main multi-step wizard view where the user builds and orders a
 * custom car: model &amp; variant, engine &amp; transmission, color,
 * equipment, interior, and finally a summary with order placement.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Car Configurator")
public class ConfiguratorView extends VerticalLayout {

    private final List<AbstractWizardStep> steps;
    private final HorizontalLayout stepIndicator = new HorizontalLayout();
    private final ProgressBar progressBar = new ProgressBar();
    private final Div stepContentContainer = new Div();
    private final Button backButton = new Button("Back");
    private final Button nextButton = new Button("Next");
    private final CarConfigurationState state;

    private int currentStepIndex = 0;

    public ConfiguratorView(CarConfigurationState state,
                             CarModelRepository modelRepository,
                             CarColorRepository colorRepository,
                             CarEquipmentRepository equipmentRepository,
                             CarOrderService orderService) {
        this.state = state;

        ModelVariantStep modelVariantStep = new ModelVariantStep(state, modelRepository);
        EngineTransmissionStep engineTransmissionStep = new EngineTransmissionStep(state);
        ColorStep colorStep = new ColorStep(state, colorRepository);
        EquipmentStep equipmentStep = new EquipmentStep(state, equipmentRepository);
        InteriorStep interiorStep = new InteriorStep(state);
        SummaryStep summaryStep = new SummaryStep(state, orderService);
        summaryStep.setOnOrderPlaced(this::onOrderPlaced);

        this.steps = List.of(modelVariantStep, engineTransmissionStep, colorStep,
                equipmentStep, interiorStep, summaryStep);

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        progressBar.setWidthFull();
        progressBar.setMin(0);
        progressBar.setMax(steps.size() - 1);

        stepIndicator.setWidthFull();
        stepIndicator.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        stepContentContainer.setWidthFull();
        stepContentContainer.getStyle().set("flex-grow", "1").set("padding", "16px 0");

        backButton.addClickListener(e -> goTo(currentStepIndex - 1));
        nextButton.addClickListener(e -> attemptGoNext());
        nextButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout navigation = new HorizontalLayout(backButton, nextButton);
        navigation.setWidthFull();
        navigation.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        VerticalLayout header = new VerticalLayout(buildStepLabels(), progressBar);
        header.setPadding(false);
        header.setSpacing(true);

        add(header, stepContentContainer, navigation);
        setFlexGrow(1, stepContentContainer);

        goTo(0);
    }

    private HorizontalLayout buildStepLabels() {
        stepIndicator.removeAll();
        for (int i = 0; i < steps.size(); i++) {
            Span label = new Span((i + 1) + ". " + steps.get(i).getStepTitle());
            label.getStyle().set("font-size", "0.85em");
            stepIndicator.add(label);
        }
        return stepIndicator;
    }

    private void refreshStepLabelStyles() {
        for (int i = 0; i < stepIndicator.getComponentCount(); i++) {
            Span label = (Span) stepIndicator.getComponentAt(i);
            if (i == currentStepIndex) {
                label.getStyle().set("font-weight", "700").set("color", "var(--lumo-primary-text-color)");
            } else if (i < currentStepIndex) {
                label.getStyle().set("font-weight", "600").set("color", "var(--lumo-success-text-color)");
            } else {
                label.getStyle().set("font-weight", "400").set("color", "var(--lumo-secondary-text-color)");
            }
        }
    }

    private void attemptGoNext() {
        AbstractWizardStep current = steps.get(currentStepIndex);
        if (!current.isValid()) {
            Notification notification = Notification.show(current.getValidationMessage(), 3500,
                    Notification.Position.MIDDLE);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        goTo(currentStepIndex + 1);
    }

    private void goTo(int index) {
        if (index < 0 || index >= steps.size()) {
            return;
        }
        currentStepIndex = index;
        AbstractWizardStep step = steps.get(currentStepIndex);
        step.onEnter();

        stepContentContainer.removeAll();
        stepContentContainer.add(step);

        progressBar.setValue((double) currentStepIndex);
        refreshStepLabelStyles();

        backButton.setEnabled(currentStepIndex > 0);
        boolean lastStep = currentStepIndex == steps.size() - 1;
        nextButton.setVisible(!lastStep);
    }

    private void onOrderPlaced(CarOrder order) {
        state.reset();
        goTo(0);
    }
}
