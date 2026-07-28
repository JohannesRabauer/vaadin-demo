package com.example.carconfigurator.ui.steps;

import com.example.carconfigurator.domain.CarOrder;
import com.example.carconfigurator.domain.Equipment;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.ui.ConfiguratorState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.math.BigDecimal;

public class SummaryOrderStep extends VerticalLayout {

    private final ConfiguratorState state;
    private final CarConfiguratorService service;
    private boolean ordered = false;
    private final Runnable onOrderPlaced;

    public SummaryOrderStep(CarConfiguratorService service, ConfiguratorState state,
                             Runnable onOrderPlaced) {
        this.service = service;
        this.state = state;
        this.onOrderPlaced = onOrderPlaced;
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        buildSummary();
    }

    private void buildSummary() {
        removeAll();

        add(new H3("Step 6 — Summary & Order"));
        add(new Paragraph("Review your configuration below and place your order."));

        BigDecimal total = service.computeTotalPrice(
                state.getCarModel(),
                state.getVariant(),
                state.getColor(),
                state.getEngineType(),
                state.getSelectedEquipment()
        );

        // Summary card container
        Div card = new Div();
        card.getStyle()
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "8px")
                .set("padding", "var(--lumo-space-l)")
                .set("max-width", "600px");

        // Color swatch
        Div swatch = new Div();
        swatch.getStyle()
                .set("width", "20px")
                .set("height", "20px")
                .set("border-radius", "50%")
                .set("background", state.getColor().getHexCode())
                .set("border", "1px solid var(--lumo-contrast-30pct)")
                .set("display", "inline-block")
                .set("vertical-align", "middle")
                .set("margin-right", "6px");

        card.add(summaryRow("Model",       state.getCarModel().getName() + " — " + state.getCarModel().getCategory()));
        card.add(summaryRow("Variant",     state.getVariant()));
        card.add(summaryRow("Base Price",  "€" + fmt(state.getCarModel().getBasePrice())));

        // Color row with swatch
        HorizontalLayout colorRow = new HorizontalLayout(swatch,
                new Span(state.getColor().getName() + " (" + state.getColor().getHexCode() + ")"));
        colorRow.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        colorRow.setSpacing(false);
        card.add(labeledRow("Color", colorRow));

        card.add(summaryRow("Engine",      state.getEngineType()));
        card.add(summaryRow("Transmission",state.getTransmission()));

        // Equipment list
        if (!state.getSelectedEquipment().isEmpty()) {
            Div eqDiv = new Div();
            for (Equipment e : state.getSelectedEquipment()) {
                eqDiv.add(new Div(new Span("• " + e.getName() + " (+€" + e.getPriceDelta().toPlainString() + ")")));
            }
            card.add(labeledRow("Equipment", eqDiv));
        } else {
            card.add(summaryRow("Equipment", "None selected"));
        }

        card.add(summaryRow("Upholstery",  String.join(", ", state.getUpholsteryOptions())));

        // Interior sub-options
        String interiorOpts = state.getInteriorOptions();
        if (interiorOpts != null && !interiorOpts.isBlank()) {
            String[] parts = interiorOpts.split(";");
            card.add(summaryRow("Seat Heating",     parts.length > 0 ? parts[0] : "None"));
            card.add(summaryRow("Ambient Lighting", parts.length > 1 ? parts[1] : "None"));
            card.add(summaryRow("Dashboard Trim",   parts.length > 2 ? parts[2] : "Piano Black"));
        }

        // Separator
        Hr hr = new Hr();
        hr.getStyle().set("margin", "var(--lumo-space-m) 0");
        card.add(hr);

        // Total price
        Div totalRow = new Div();
        totalRow.getStyle().set("display", "flex").set("justify-content", "space-between").set("align-items", "center");
        Span totalLabel = new Span("Total Price");
        totalLabel.getStyle().set("font-weight", "700").set("font-size", "var(--lumo-font-size-l)");
        Span totalValue = new Span("€" + fmt(total));
        totalValue.getStyle().set("font-weight", "700").set("font-size", "var(--lumo-font-size-xl)")
                .set("color", "var(--lumo-primary-text-color)");
        totalRow.add(totalLabel, totalValue);
        card.add(totalRow);

        add(card);

        // Place Order button
        Button orderBtn = new Button("Place Order");
        orderBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        orderBtn.setWidth("200px");
        orderBtn.addClickListener(e -> placeOrder(total));

        add(orderBtn);
    }

    private void placeOrder(BigDecimal total) {
        if (ordered) return;
        ordered = true;

        CarOrder order = new CarOrder();
        order.setCarModel(state.getCarModel());
        order.setVariant(state.getVariant());
        order.setColor(state.getColor());
        order.setEngineType(state.getEngineType());
        order.setTransmission(state.getTransmission());
        order.setEquipment(state.getSelectedEquipment());
        order.setUpholstery(String.join(", ", state.getUpholsteryOptions()));
        order.setInteriorOptions(state.getInteriorOptions());
        order.setTotalPrice(total);

        CarOrder saved = service.placeOrder(order);

        Notification notification = new Notification(
                "✅ Order " + saved.getOrderNumber() + " placed successfully! Total: €" + fmt(saved.getTotalPrice()),
                5000,
                Notification.Position.TOP_CENTER
        );
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();

        onOrderPlaced.run();
    }

    private Div summaryRow(String label, String value) {
        Div row = new Div();
        row.getStyle().set("display", "flex").set("gap", "var(--lumo-space-s)")
                .set("padding", "4px 0").set("border-bottom", "1px solid var(--lumo-contrast-10pct)");
        Span lbl = new Span(label + ":");
        lbl.getStyle().set("min-width", "160px").set("color", "var(--lumo-secondary-text-color)");
        Span val = new Span(value);
        row.add(lbl, val);
        return row;
    }

    private Div labeledRow(String label, com.vaadin.flow.component.Component valueComp) {
        Div row = new Div();
        row.getStyle().set("display", "flex").set("gap", "var(--lumo-space-s)").set("align-items", "flex-start")
                .set("padding", "4px 0").set("border-bottom", "1px solid var(--lumo-contrast-10pct)");
        Span lbl = new Span(label + ":");
        lbl.getStyle().set("min-width", "160px").set("color", "var(--lumo-secondary-text-color)");
        row.add(lbl, valueComp);
        return row;
    }

    private String fmt(BigDecimal value) {
        return String.format("%,.2f", value);
    }

    public boolean isValid() {
        return !ordered;
    }
}
