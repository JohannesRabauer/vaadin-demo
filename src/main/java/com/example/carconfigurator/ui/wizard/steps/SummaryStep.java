package com.example.carconfigurator.ui.wizard.steps;

import com.example.carconfigurator.domain.CarColor;
import com.example.carconfigurator.domain.CarEquipment;
import com.example.carconfigurator.domain.CarOrder;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.service.CarOrderService;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Step 6: read-only summary of all wizard choices with the computed total
 * price and a "Place Order" action that persists the {@link CarOrder}.
 */
public class SummaryStep extends AbstractWizardStep {

    private final CarOrderService orderService;
    private final VerticalLayout summaryCard = new VerticalLayout();
    private final NumberFormat currencyFormat = createCurrencyFormat();
    private Consumer<CarOrder> onOrderPlaced = order -> { };

    public SummaryStep(CarConfigurationState state, CarOrderService orderService) {
        super(state);
        this.orderService = orderService;

        H3 heading = new H3("Summary & Order");
        Paragraph info = new Paragraph("Review your configuration below and place your order when ready.");

        summaryCard.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-base-color)")
                .set("box-shadow", "0 2px 6px rgba(0,0,0,0.12)");
        summaryCard.setPadding(true);
        summaryCard.setMaxWidth("640px");

        Button placeOrder = new Button("Place Order", e -> placeOrder());
        placeOrder.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        add(heading, info, summaryCard, placeOrder);
    }

    public void setOnOrderPlaced(Consumer<CarOrder> onOrderPlaced) {
        this.onOrderPlaced = onOrderPlaced;
    }

    private void placeOrder() {
        if (state.getModel() == null || state.getColor() == null) {
            Notification notification = Notification.show(
                    "Please complete all previous steps before placing the order.", 4000,
                    Notification.Position.MIDDLE);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        CarOrder order = orderService.placeOrder(state);
        Notification notification = Notification.show(
                "Order #" + order.getId() + " placed successfully! Total: "
                        + currencyFormat.format(order.getTotalPrice()),
                5000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        onOrderPlaced.accept(order);
    }

    private static NumberFormat createCurrencyFormat() {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(0);
        return format;
    }

    private void refreshSummary() {
        summaryCard.removeAll();

        summaryCard.add(row("Model", state.getModel() != null ? state.getModel().getName() : "-"));
        summaryCard.add(row("Variant", state.getVariant().getLabel()));
        summaryCard.add(row("Engine", state.getEngine().getLabel()));
        summaryCard.add(row("Transmission", state.getTransmission().getLabel()));

        CarColor color = state.getColor();
        if (color != null) {
            Div swatch = new Div();
            swatch.setWidth("18px");
            swatch.setHeight("18px");
            swatch.getStyle().set("background-color", color.getHexCode())
                    .set("border-radius", "4px")
                    .set("display", "inline-block")
                    .set("margin-right", "8px")
                    .set("vertical-align", "middle")
                    .set("border", "1px solid var(--lumo-contrast-30pct)");
            HorizontalLayout colorRow = new HorizontalLayout(swatch, new Span(color.getName()));
            colorRow.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
            summaryCard.add(labelled("Color", colorRow));
        }

        if (!state.getSelectedEquipment().isEmpty()) {
            StringBuilder equipmentNames = new StringBuilder();
            for (CarEquipment equipment : state.getSelectedEquipment()) {
                if (equipmentNames.length() > 0) {
                    equipmentNames.append(", ");
                }
                equipmentNames.append(equipment.getName());
            }
            summaryCard.add(row("Equipment", equipmentNames.toString()));
        } else {
            summaryCard.add(row("Equipment", "None selected"));
        }

        if (!state.getUpholsteryMaterials().isEmpty()) {
            StringBuilder materials = new StringBuilder();
            state.getUpholsteryMaterials().forEach(m -> {
                if (materials.length() > 0) {
                    materials.append(", ");
                }
                materials.append(m.getLabel());
            });
            summaryCard.add(row("Upholstery", materials.toString()));
        }

        if (!state.getInteriorOptions().isEmpty()) {
            StringBuilder interior = new StringBuilder();
            state.getInteriorOptions().forEach((category, choice) -> {
                if (interior.length() > 0) {
                    interior.append(", ");
                }
                interior.append(category).append(": ").append(choice);
            });
            summaryCard.add(row("Interior", interior.toString()));
        }

        summaryCard.add(new Hr());

        Span totalLabel = new Span("Total price: " + currencyFormat.format(state.computeTotalPrice()));
        totalLabel.getStyle().set("font-size", "1.3em").set("font-weight", "700");
        summaryCard.add(totalLabel);
    }

    private HorizontalLayout row(String label, String value) {
        return labelled(label, new Span(value));
    }

    private HorizontalLayout labelled(String label, com.vaadin.flow.component.Component valueComponent) {
        Span labelSpan = new Span(label + ":");
        labelSpan.getStyle().set("font-weight", "600").set("min-width", "140px").set("display", "inline-block");
        HorizontalLayout layout = new HorizontalLayout(labelSpan, valueComponent);
        layout.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        layout.setPadding(false);
        layout.setSpacing(true);
        return layout;
    }

    @Override
    public String getStepTitle() {
        return "Summary & Order";
    }

    @Override
    public void onEnter() {
        refreshSummary();
    }
}
