package com.example.carconfigurator.ui;

import com.example.carconfigurator.model.*;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Route(value = "summary", layout = MainLayout.class)
@PageTitle("Summary & Order | Car Configurator")
public class SummaryView extends VerticalLayout {

    private final CarConfiguratorService service;
    private final WizardState wizardState;
    private VerticalLayout summaryCard;

    @Autowired
    public SummaryView(CarConfiguratorService service, WizardState wizardState) {
        this.service = service;
        this.wizardState = wizardState;
        buildUI();
    }

    @Override
    protected void onAttach(com.vaadin.flow.component.AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        refreshSummary();
    }

    private void buildUI() {
        setSpacing(true);
        setPadding(true);
        setMaxWidth("900px");
        getStyle().set("margin", "0 auto");

        add(new WizardProgressBar(6));
        add(new H2("Step 6: Summary & Order"));

        summaryCard = new VerticalLayout();
        summaryCard.setSpacing(false);
        summaryCard.setPadding(true);
        summaryCard.getStyle()
            .set("background", "var(--lumo-contrast-5pct)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("border", "1px solid var(--lumo-contrast-20pct)");

        Button backBtn = new Button("← Back to Interior", e ->
            getUI().ifPresent(ui -> ui.navigate(InteriorView.class)));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button placeOrderBtn = new Button("🚗 Place Order", e -> placeOrder());
        placeOrderBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        placeOrderBtn.getStyle()
            .set("font-size", "var(--lumo-font-size-l)")
            .set("min-width", "200px");

        Button resetBtn = new Button("Start Over", e -> {
            wizardState.reset();
            getUI().ifPresent(ui -> ui.navigate(ModelVariantView.class));
        });
        resetBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);

        HorizontalLayout buttons = new HorizontalLayout(backBtn, placeOrderBtn, resetBtn);
        buttons.setAlignItems(FlexComponent.Alignment.CENTER);
        buttons.setSpacing(true);
        buttons.getStyle().set("margin-top", "var(--lumo-space-m)");

        add(summaryCard, buttons);
    }

    private void refreshSummary() {
        summaryCard.removeAll();

        // Validate state completeness
        if (!wizardState.isStep1Complete()) {
            summaryCard.add(new Paragraph("⚠ Please complete Model & Variant selection first."));
            return;
        }

        BigDecimal total = service.calculateTotal(
            wizardState.getSelectedModel(),
            wizardState.getSelectedVariant(),
            wizardState.getSelectedColor(),
            wizardState.getSelectedEngine(),
            wizardState.getSelectedTransmission(),
            wizardState.getSelectedEquipment()
        );
        wizardState.setTotalPrice(total);

        // Header row
        H3 configTitle = new H3("Your Configuration");
        configTitle.getStyle().set("margin", "0 0 var(--lumo-space-m) 0");
        summaryCard.add(configTitle);

        // Color swatch inline
        CarColor color = wizardState.getSelectedColor();
        String colorHex = color != null ? color.getHexCode() : "#cccccc";
        String colorName = color != null ? color.toString() : "Not selected";

        Div colorSwatch = new Div();
        colorSwatch.setWidth("24px");
        colorSwatch.setHeight("24px");
        colorSwatch.getStyle()
            .set("background-color", colorHex)
            .set("border-radius", "50%")
            .set("border", "2px solid var(--lumo-contrast-30pct)")
            .set("display", "inline-block")
            .set("vertical-align", "middle")
            .set("margin-right", "8px");

        // Summary rows
        CarModel model = wizardState.getSelectedModel();
        Variant variant = wizardState.getSelectedVariant();
        Engine engine = wizardState.getSelectedEngine();
        Transmission transmission = wizardState.getSelectedTransmission();
        List<Equipment> equipment = wizardState.getSelectedEquipment();
        String upholstery = wizardState.getUpholstery();
        List<String> interiorOpts = wizardState.getInteriorOptions();

        summaryCard.add(summaryRow("Model", model != null ? model.getManufacturer() + " " + model.getName() : "—",
            model != null ? formatPrice(model.getBasePrice()) : "—"));
        summaryCard.add(summaryRow("Variant", variant != null ? variant.getTier() : "—",
            variant != null ? "+" + formatPrice(variant.getPriceDelta()) : "—"));
        summaryCard.add(summaryDivider());
        summaryCard.add(summaryRow("Engine", engine != null ? engine.toString() : "Not selected",
            engine != null ? "+" + formatPrice(engine.getPriceDelta()) : "—"));
        summaryCard.add(summaryRow("Transmission", transmission != null ? transmission.toString() : "Not selected",
            transmission != null ? "+" + formatPrice(transmission.getPriceDelta()) : "—"));
        summaryCard.add(summaryDivider());

        // Color row with swatch
        HorizontalLayout colorRow = new HorizontalLayout();
        colorRow.setAlignItems(FlexComponent.Alignment.CENTER);
        Span colorLabel = new Span("Color");
        colorLabel.setWidth("160px");
        colorLabel.getStyle().set("color", "var(--lumo-secondary-text-color)");
        Span colorValue = new Span();
        colorValue.getElement().setProperty("innerHTML",
            "<span style='display:inline-block;width:16px;height:16px;border-radius:50%;background:"
            + colorHex + ";border:1px solid #ccc;vertical-align:middle;margin-right:6px;'></span>"
            + colorName);
        Span colorPrice = new Span(color != null ? "+" + formatPrice(color.getPriceDelta()) : "—");
        colorPrice.getStyle().set("font-weight", "bold").set("color", "var(--lumo-success-text-color)");
        colorRow.add(colorLabel, colorValue, colorPrice);
        colorRow.setFlexGrow(1, colorValue);
        summaryCard.add(colorRow);
        summaryCard.add(summaryDivider());

        // Equipment
        summaryCard.add(sectionHeader("Optional Equipment"));
        if (equipment == null || equipment.isEmpty()) {
            summaryCard.add(summaryRow("Equipment", "None selected", "—"));
        } else {
            BigDecimal equipTotal = BigDecimal.ZERO;
            for (Equipment eq : equipment) {
                summaryCard.add(summaryRow("  " + eq.getCategory(), eq.getName(),
                    "+" + formatPrice(eq.getPriceDelta())));
                equipTotal = equipTotal.add(eq.getPriceDelta());
            }
            summaryCard.add(summaryRow("Equipment total", "", "+" + formatPrice(equipTotal)));
        }
        summaryCard.add(summaryDivider());

        // Interior
        summaryCard.add(sectionHeader("Interior"));
        summaryCard.add(summaryRow("Upholstery", upholstery != null ? upholstery : "Standard Fabric", "incl."));
        if (interiorOpts != null && !interiorOpts.isEmpty()) {
            for (String opt : interiorOpts) {
                String display = opt.contains(":") ? opt.substring(opt.indexOf(':') + 1) : opt;
                summaryCard.add(summaryRow("  Option", display, "incl."));
            }
        }
        summaryCard.add(summaryDivider());

        // Total price
        Div totalRow = new Div();
        totalRow.getStyle()
            .set("display", "flex")
            .set("justify-content", "space-between")
            .set("align-items", "center")
            .set("padding", "var(--lumo-space-m) 0")
            .set("border-top", "2px solid var(--lumo-contrast-30pct)")
            .set("margin-top", "var(--lumo-space-s)");

        Span totalLabel = new Span("TOTAL PRICE");
        totalLabel.getStyle().set("font-size", "var(--lumo-font-size-l)").set("font-weight", "bold");

        Span totalValue = new Span(formatPrice(total));
        totalValue.getStyle()
            .set("font-size", "var(--lumo-font-size-xxl)")
            .set("font-weight", "bold")
            .set("color", "var(--lumo-primary-color)");

        totalRow.add(totalLabel, totalValue);
        summaryCard.add(totalRow);
    }

    private HorizontalLayout summaryRow(String label, String value, String price) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setWidthFull();
        row.setPadding(false);
        row.setSpacing(false);
        row.getStyle().set("padding", "2px 0");

        Span labelSpan = new Span(label);
        labelSpan.setWidth("180px");
        labelSpan.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "var(--lumo-font-size-s)");

        Span valueSpan = new Span(value);
        valueSpan.getStyle().set("font-size", "var(--lumo-font-size-s)");

        Span priceSpan = new Span(price);
        priceSpan.getStyle()
            .set("font-size", "var(--lumo-font-size-s)")
            .set("font-weight", "bold")
            .set("color", "var(--lumo-success-text-color)")
            .set("margin-left", "auto");

        row.add(labelSpan, valueSpan, priceSpan);
        row.setFlexGrow(1, valueSpan);
        return row;
    }

    private Hr summaryDivider() {
        Hr hr = new Hr();
        hr.getStyle().set("margin", "var(--lumo-space-xs) 0").set("border-color", "var(--lumo-contrast-10pct)");
        return hr;
    }

    private Span sectionHeader(String text) {
        Span header = new Span(text);
        header.getStyle()
            .set("font-weight", "bold")
            .set("font-size", "var(--lumo-font-size-s)")
            .set("color", "var(--lumo-primary-text-color)")
            .set("text-transform", "uppercase")
            .set("letter-spacing", "0.05em")
            .set("margin-top", "var(--lumo-space-s)")
            .set("display", "block");
        return header;
    }

    private void placeOrder() {
        if (!wizardState.isStep1Complete()) {
            Notification.show("Please complete all required steps before placing an order.",
                4000, Notification.Position.MIDDLE);
            return;
        }

        CarOrder order = new CarOrder();
        order.setCarModel(wizardState.getSelectedModel());
        order.setVariant(wizardState.getSelectedVariant());
        order.setColor(wizardState.getSelectedColor());
        order.setEngine(wizardState.getSelectedEngine());
        order.setTransmission(wizardState.getSelectedTransmission());
        order.setSelectedEquipment(new java.util.ArrayList<>(wizardState.getSelectedEquipment()));
        order.setUpholstery(wizardState.getUpholstery() != null ? wizardState.getUpholstery() : "Standard Fabric");
        order.setInteriorOptions(new java.util.ArrayList<>(wizardState.getInteriorOptions()));
        order.setTotalPrice(wizardState.getTotalPrice());

        CarOrder saved = service.placeOrder(order);

        Notification notification = Notification.show(
            "✓ Order #" + saved.getId() + " confirmed! Your "
            + wizardState.getSelectedModel().getManufacturer() + " "
            + wizardState.getSelectedModel().getName()
            + " (" + formatPrice(wizardState.getTotalPrice()) + ") is being processed.",
            6000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        wizardState.reset();
        getUI().ifPresent(ui -> ui.navigate(ModelVariantView.class));
    }

    private String formatPrice(BigDecimal price) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price);
    }
}
