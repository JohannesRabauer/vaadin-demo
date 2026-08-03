package com.example.carconfigurator.ui.wizard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.example.carconfigurator.service.CarConfigurationState;

/**
 * Base class for a single page of the car configurator wizard.
 */
public abstract class AbstractWizardStep extends VerticalLayout {

    protected final CarConfigurationState state;

    protected AbstractWizardStep(CarConfigurationState state) {
        this.state = state;
        setPadding(false);
        setSpacing(true);
        setSizeFull();
    }

    /** Short title shown in the progress indicator. */
    public abstract String getStepTitle();

    /** Called every time the wizard navigates to this step, to refresh its UI from the shared state. */
    public void onEnter() {
        // no-op by default
    }

    /** Whether the user is allowed to move to the next step. */
    public boolean isValid() {
        return true;
    }

    /** Message shown to the user when {@link #isValid()} returns false. */
    public String getValidationMessage() {
        return "Please complete this step before continuing.";
    }

    public Component asComponent() {
        return this;
    }
}
