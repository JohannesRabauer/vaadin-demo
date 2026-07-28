package com.example.carconfigurator.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class WizardProgressBar extends HorizontalLayout {

    private static final String[] STEP_LABELS = {
        "Model", "Engine", "Color", "Equipment", "Interior", "Summary"
    };

    public WizardProgressBar(int currentStep) {
        setWidthFull();
        setSpacing(false);
        getStyle()
            .set("background", "var(--lumo-contrast-5pct)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("padding", "var(--lumo-space-s)")
            .set("margin-bottom", "var(--lumo-space-m)")
            .set("gap", "0");

        for (int i = 1; i <= STEP_LABELS.length; i++) {
            add(createStep(i, currentStep));
        }
    }

    private Div createStep(int stepNumber, int currentStep) {
        Div step = new Div();
        step.setWidthFull();
        step.getStyle()
            .set("text-align", "center")
            .set("padding", "var(--lumo-space-xs) var(--lumo-space-s)")
            .set("border-radius", "var(--lumo-border-radius-s)")
            .set("font-size", "var(--lumo-font-size-s)")
            .set("font-weight", stepNumber == currentStep ? "bold" : "normal")
            .set("color", stepNumber < currentStep
                    ? "var(--lumo-success-text-color)"
                    : (stepNumber == currentStep
                            ? "var(--lumo-primary-text-color)"
                            : "var(--lumo-secondary-text-color)"))
            .set("background", stepNumber == currentStep
                    ? "var(--lumo-primary-color-10pct)"
                    : "transparent");

        String label = (stepNumber < currentStep ? "✓ " : stepNumber + ". ")
                + STEP_LABELS[stepNumber - 1];
        step.add(new Span(label));
        return step;
    }
}
