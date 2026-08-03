package com.example.carconfigurator.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * A simple horizontal progress indicator shown at the top of every wizard step,
 * highlighting the current step and marking completed ones.
 */
public class WizardProgress extends HorizontalLayout {

    public static final String[] STEP_LABELS = {
            "Model & Variant", "Engine & Transmission", "Color", "Equipment", "Interior", "Summary & Order"
    };

    public WizardProgress(int currentStepIndex) {
        addClassNames(LumoUtility.Padding.MEDIUM, LumoUtility.Width.FULL);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        setWidthFull();

        for (int i = 0; i < STEP_LABELS.length; i++) {
            add(createStep(i, currentStepIndex));
            if (i < STEP_LABELS.length - 1) {
                add(createConnector(i < currentStepIndex));
            }
        }
    }

    private Component createStep(int index, int currentStepIndex) {
        HorizontalLayout stepLayout = new HorizontalLayout();
        stepLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        stepLayout.setSpacing(true);

        Span bubble = new Span(String.valueOf(index + 1));
        bubble.getElement().getStyle().set("border-radius", "50%");
        bubble.getElement().getStyle().set("width", "28px");
        bubble.getElement().getStyle().set("height", "28px");
        bubble.getElement().getStyle().set("display", "flex");
        bubble.getElement().getStyle().set("align-items", "center");
        bubble.getElement().getStyle().set("justify-content", "center");
        bubble.getElement().getStyle().set("font-weight", "600");
        bubble.getElement().getStyle().set("font-size", "0.85rem");

        if (index < currentStepIndex) {
            bubble.getElement().getStyle().set("background", "var(--lumo-success-color)");
            bubble.getElement().getStyle().set("color", "var(--lumo-success-contrast-color)");
        } else if (index == currentStepIndex) {
            bubble.getElement().getStyle().set("background", "var(--lumo-primary-color)");
            bubble.getElement().getStyle().set("color", "var(--lumo-primary-contrast-color)");
        } else {
            bubble.getElement().getStyle().set("background", "var(--lumo-contrast-10pct)");
            bubble.getElement().getStyle().set("color", "var(--lumo-secondary-text-color)");
        }

        Span label = new Span(STEP_LABELS[index]);
        label.getElement().getStyle().set("font-size", "0.85rem");
        if (index == currentStepIndex) {
            label.getElement().getStyle().set("font-weight", "600");
        } else {
            label.getElement().getStyle().set("color", "var(--lumo-secondary-text-color)");
        }

        stepLayout.add(bubble, label);
        return stepLayout;
    }

    private Component createConnector(boolean completed) {
        Div line = new Div();
        line.getElement().getStyle().set("width", "32px");
        line.getElement().getStyle().set("height", "2px");
        line.getElement().getStyle().set("background",
                completed ? "var(--lumo-success-color)" : "var(--lumo-contrast-20pct)");
        return line;
    }
}
