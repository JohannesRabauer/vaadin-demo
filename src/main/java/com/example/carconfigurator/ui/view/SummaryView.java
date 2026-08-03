package com.example.carconfigurator.ui.view;

import java.util.stream.Collectors;

import com.example.carconfigurator.entity.CarOrder;
import com.example.carconfigurator.ui.CarConfiguration;
import com.example.carconfigurator.ui.MainLayout;
import com.example.carconfigurator.ui.WizardProgress;
import com.example.carconfigurator.service.OrderService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Wizard step 6: read-only summary of the whole configuration with computed total price,
 * plus a "Place Order" action that persists the {@link CarOrder} via {@link OrderService}.
 */
@Route(value = "summary", layout = MainLayout.class)
@PageTitle("Summary & Order | Car Configurator")
public class SummaryView extends VerticalLayout implements BeforeEnterObserver {

    private final CarConfiguration configuration;
    private final OrderService orderService;
    private final VerticalLayout summaryCard = new VerticalLayout();
    private final TextField customerNameField = new TextField("Your name");
    private final Button placeOrderButton = new Button("Place Order");

    public SummaryView(CarConfiguration configuration, OrderService orderService) {
        this.configuration = configuration;
        this.orderService = orderService;
        setSizeFull();
        setSpacing(false);
        setPadding(false);

        add(new WizardProgress(5));

        VerticalLayout content = new VerticalLayout();
        content.setMaxWidth("800px");
        content.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.Padding.LARGE);

        H2 heading = new H2("Review & place your order");
        Paragraph intro = new Paragraph("Double-check your configuration below, then place your order.");

        summaryCard.addClassNames(LumoUtility.Background.CONTRAST_5, LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.LARGE);
        summaryCard.setSpacing(false);

        customerNameField.setWidthFull();
        customerNameField.addValueChangeListener(event -> configuration.setCustomerName(event.getValue()));

        placeOrderButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        placeOrderButton.addClickListener(event -> placeOrder());

        Button back = new Button("Back", event -> getUI().ifPresent(ui -> ui.navigate(InteriorView.class)));

        HorizontalLayout nav = new HorizontalLayout(back, placeOrderButton);
        nav.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        nav.setWidthFull();
        nav.addClassNames(LumoUtility.Margin.Top.LARGE);

        content.add(heading, intro, summaryCard, customerNameField, nav);
        add(content);
    }

    private void refreshSummary() {
        summaryCard.removeAll();

        if (!configuration.isModelSelected()) {
            summaryCard.add(new Span("No car model selected yet. Please go back to step 1."));
            placeOrderButton.setEnabled(false);
            return;
        }
        placeOrderButton.setEnabled(true);

        summaryCard.add(summaryRow("Model", configuration.getModel().getName() + " (" + configuration.getModel().getCategory() + ")"));
        summaryCard.add(summaryRow("Variant", configuration.getVariant().getLabel()));
        summaryCard.add(summaryRow("Engine", configuration.getEngine().getLabel() + " - " + configuration.getEngine().getDescription()));
        summaryCard.add(summaryRow("Transmission", configuration.getTransmission().getLabel()));
        summaryCard.add(summaryRow("Color", configuration.getColor() != null ? configuration.getColor().getName() : "Not selected"));

        if (configuration.getColor() != null) {
            Div swatch = new Div();
            swatch.setWidth("18px");
            swatch.setHeight("18px");
            swatch.getStyle().set("display", "inline-block");
            swatch.getStyle().set("border-radius", "50%");
            swatch.getStyle().set("background", configuration.getColor().getHex());
            swatch.getStyle().set("vertical-align", "middle");
            swatch.getStyle().set("margin-left", "8px");
            summaryCard.getComponentAt(summaryCard.getComponentCount() - 1).getElement().appendChild(swatch.getElement());
        }

        String equipmentText = configuration.getSelectedEquipment().isEmpty() ? "None"
                : configuration.getSelectedEquipment().stream()
                        .map(e -> e.getName() + " (+$" + e.getPriceDelta().toPlainString() + ")")
                        .collect(Collectors.joining(", "));
        summaryCard.add(summaryRow("Equipment", equipmentText));

        String upholsteryText = configuration.getUpholsteryOptions().isEmpty() ? "None"
                : String.join(", ", configuration.getUpholsteryOptions());
        summaryCard.add(summaryRow("Upholstery", upholsteryText));

        if (!configuration.getInteriorDetails().isEmpty()) {
            String detailsText = configuration.getInteriorDetails().entrySet().stream()
                    .map(entry -> entry.getKey() + ": " + entry.getValue())
                    .collect(Collectors.joining(" | "));
            summaryCard.add(summaryRow("Interior details", detailsText));
        }

        summaryCard.add(new Hr());

        H3 totalHeading = new H3("Total: $" + configuration.getTotalPrice().toPlainString());
        totalHeading.getStyle().set("color", "var(--lumo-primary-text-color)");
        summaryCard.add(totalHeading);
    }

    private Div summaryRow(String label, String value) {
        Div row = new Div();
        row.addClassNames(LumoUtility.Padding.Vertical.XSMALL);

        Span labelSpan = new Span(label + ": ");
        labelSpan.getStyle().set("font-weight", "600");

        Span valueSpan = new Span(value);

        row.add(labelSpan, valueSpan);
        return row;
    }

    private void placeOrder() {
        if (!configuration.isModelSelected()) {
            Notification notification = Notification.show("Please complete the configuration before ordering.", 3000,
                    Notification.Position.MIDDLE);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        CarOrder order = new CarOrder();
        order.setModel(configuration.getModel());
        order.setVariant(configuration.getVariant());
        order.setColor(configuration.getColor());
        order.setEngine(configuration.getEngine());
        order.setTransmission(configuration.getTransmission());
        order.setEquipmentItems(new java.util.HashSet<>(configuration.getSelectedEquipment()));
        order.setUpholsteryOptions(new java.util.HashSet<>(configuration.getUpholsteryOptions()));
        order.setInteriorDetails(new java.util.HashMap<>(configuration.getInteriorDetails()));
        order.setTotalPrice(configuration.getTotalPrice());
        order.setCustomerName(configuration.getCustomerName() == null || configuration.getCustomerName().isBlank()
                ? "Guest"
                : configuration.getCustomerName());

        CarOrder saved = orderService.placeOrder(order);

        Notification notification = Notification.show(
                "Order #" + saved.getId() + " placed successfully! Total: $" + saved.getTotalPrice().toPlainString(),
                5000, Notification.Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        configuration.reset();
        getUI().ifPresent(ui -> ui.navigate(ModelVariantView.class));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        customerNameField.setValue(configuration.getCustomerName() == null ? "" : configuration.getCustomerName());
        refreshSummary();
    }
}
