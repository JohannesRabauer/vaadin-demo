package com.example.carconfigurator.ui;

import com.example.carconfigurator.model.Equipment;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropEffect;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Route(value = "equipment", layout = MainLayout.class)
@PageTitle("Equipment | Car Configurator")
public class EquipmentView extends VerticalLayout {

    private final CarConfiguratorService service;
    private final WizardState wizardState;

    private VerticalLayout availablePanel;
    private VerticalLayout selectedPanel;
    private Span totalEquipmentLabel;

    private final List<Equipment> available = new ArrayList<>();
    private final List<Equipment> selected = new ArrayList<>();

    @Autowired
    public EquipmentView(CarConfiguratorService service, WizardState wizardState) {
        this.service = service;
        this.wizardState = wizardState;
        buildUI();
        loadEquipment();
    }

    private void buildUI() {
        setSpacing(true);
        setPadding(true);
        setMaxWidth("1000px");
        getStyle().set("margin", "0 auto");

        add(new WizardProgressBar(4));
        add(new H2("Step 4: Optional Equipment"));

        Paragraph hint = new Paragraph(
            "Drag packages from the Available list into the Selected column, or click the → / ← buttons.");
        hint.getStyle().set("color", "var(--lumo-secondary-text-color)").set("margin", "0");

        // Available panel
        availablePanel = new VerticalLayout();
        availablePanel.setSpacing(true);
        availablePanel.setPadding(true);
        availablePanel.setMinHeight("300px");
        availablePanel.getStyle()
            .set("background", "var(--lumo-contrast-5pct)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("border", "2px dashed var(--lumo-contrast-20pct)");

        DropTarget<VerticalLayout> availableDrop = DropTarget.create(availablePanel);
        availableDrop.setDropEffect(DropEffect.MOVE);
        availableDrop.addDropListener(event -> {
            event.getDragSourceComponent().ifPresent(src -> {
                if (src instanceof EquipmentCard card) {
                    if (selected.contains(card.equipment)) {
                        selected.remove(card.equipment);
                        available.add(card.equipment);
                        wizardState.getSelectedEquipment().remove(card.equipment);
                        rebuildPanels();
                    }
                }
            });
        });

        // Selected panel
        selectedPanel = new VerticalLayout();
        selectedPanel.setSpacing(true);
        selectedPanel.setPadding(true);
        selectedPanel.setMinHeight("300px");
        selectedPanel.getStyle()
            .set("background", "var(--lumo-primary-color-10pct)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("border", "2px dashed var(--lumo-primary-color-50pct)");

        DropTarget<VerticalLayout> selectedDrop = DropTarget.create(selectedPanel);
        selectedDrop.setDropEffect(DropEffect.MOVE);
        selectedDrop.addDropListener(event -> {
            event.getDragSourceComponent().ifPresent(src -> {
                if (src instanceof EquipmentCard card) {
                    if (available.contains(card.equipment)) {
                        available.remove(card.equipment);
                        selected.add(card.equipment);
                        wizardState.getSelectedEquipment().add(card.equipment);
                        rebuildPanels();
                    }
                }
            });
        });

        totalEquipmentLabel = new Span();
        totalEquipmentLabel.getStyle()
            .set("font-weight", "bold")
            .set("font-size", "var(--lumo-font-size-m)");

        H3 availTitle = new H3("Available Options");
        H3 selTitle = new H3("Selected Options");
        availTitle.getStyle().set("margin", "0 0 var(--lumo-space-s) 0");
        selTitle.getStyle().set("margin", "0 0 var(--lumo-space-s) 0");

        VerticalLayout leftBox = new VerticalLayout(availTitle, availablePanel);
        leftBox.setPadding(false);
        leftBox.setSpacing(true);
        leftBox.setWidth("50%");

        VerticalLayout rightBox = new VerticalLayout(selTitle, selectedPanel);
        rightBox.setPadding(false);
        rightBox.setSpacing(true);
        rightBox.setWidth("50%");

        HorizontalLayout dualPanel = new HorizontalLayout(leftBox, rightBox);
        dualPanel.setWidthFull();
        dualPanel.setSpacing(true);
        dualPanel.setAlignItems(Alignment.START);

        HorizontalLayout navButtons = buildNavButtons();

        add(hint, dualPanel, totalEquipmentLabel, navButtons);
    }

    private void loadEquipment() {
        List<Equipment> all = service.getAllEquipment();
        List<Equipment> alreadySelected = new ArrayList<>(wizardState.getSelectedEquipment());

        available.clear();
        selected.clear();
        selected.addAll(alreadySelected);
        for (Equipment eq : all) {
            boolean isSelected = alreadySelected.stream()
                .anyMatch(s -> s.getId().equals(eq.getId()));
            if (!isSelected) {
                available.add(eq);
            }
        }
        rebuildPanels();
    }

    private void rebuildPanels() {
        availablePanel.removeAll();
        selectedPanel.removeAll();

        if (available.isEmpty()) {
            Span empty = new Span("All options selected →");
            empty.getStyle().set("color", "var(--lumo-secondary-text-color)");
            availablePanel.add(empty);
        }
        for (Equipment eq : available) {
            EquipmentCard card = new EquipmentCard(eq, true, this);
            DragSource<EquipmentCard> drag = DragSource.create(card);
            drag.setDraggable(true);
            availablePanel.add(card);
        }

        if (selected.isEmpty()) {
            Span empty = new Span("Drag items here to add them");
            empty.getStyle().set("color", "var(--lumo-secondary-text-color)");
            selectedPanel.add(empty);
        }
        for (Equipment eq : selected) {
            EquipmentCard card = new EquipmentCard(eq, false, this);
            DragSource<EquipmentCard> drag = DragSource.create(card);
            drag.setDraggable(true);
            selectedPanel.add(card);
        }

        // Update total
        BigDecimal total = selected.stream()
            .map(Equipment::getPriceDelta)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalEquipmentLabel.setText("Equipment options total: +" + formatPrice(total)
            + " (" + selected.size() + " item(s) selected)");
    }

    void moveToSelected(Equipment equipment) {
        available.remove(equipment);
        selected.add(equipment);
        wizardState.getSelectedEquipment().add(equipment);
        rebuildPanels();
    }

    void moveToAvailable(Equipment equipment) {
        selected.remove(equipment);
        available.add(equipment);
        wizardState.getSelectedEquipment().remove(equipment);
        rebuildPanels();
    }

    private HorizontalLayout buildNavButtons() {
        Button backBtn = new Button("← Back", e ->
            getUI().ifPresent(ui -> ui.navigate(ColorPickerView.class)));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button nextBtn = new Button("Next: Interior →", e ->
            getUI().ifPresent(ui -> ui.navigate(InteriorView.class)));
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        HorizontalLayout nav = new HorizontalLayout(backBtn, nextBtn);
        nav.setSpacing(true);
        nav.getStyle().set("margin-top", "var(--lumo-space-m)");
        return nav;
    }

    private String formatPrice(BigDecimal price) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price);
    }

    // Inner card component
    static class EquipmentCard extends Div {
        final Equipment equipment;

        EquipmentCard(Equipment equipment, boolean isAvailable, EquipmentView parent) {
            this.equipment = equipment;

            getStyle()
                .set("padding", "var(--lumo-space-s) var(--lumo-space-m)")
                .set("background", "var(--lumo-base-color)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("cursor", "grab")
                .set("user-select", "none");

            // Category badge
            Span badge = new Span(equipment.getCategory());
            badge.getStyle()
                .set("font-size", "var(--lumo-font-size-xxs)")
                .set("padding", "2px 8px")
                .set("border-radius", "9999px")
                .set("font-weight", "bold")
                .set("background", getCategoryColor(equipment.getCategory()))
                .set("color", "white")
                .set("margin-right", "var(--lumo-space-s)");

            Span nameSpan = new Span(equipment.getName());
            nameSpan.getStyle()
                .set("font-weight", "bold")
                .set("font-size", "var(--lumo-font-size-s)");

            Span price = new Span("+" + NumberFormat.getCurrencyInstance(Locale.GERMANY)
                .format(equipment.getPriceDelta()));
            price.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-success-text-color)")
                .set("font-weight", "bold");

            Span desc = new Span(equipment.getDescription());
            desc.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("display", "block");

            String btnLabel = isAvailable ? "Add →" : "← Remove";
            Button actionBtn = new Button(btnLabel, e -> {
                if (isAvailable) {
                    parent.moveToSelected(equipment);
                } else {
                    parent.moveToAvailable(equipment);
                }
            });
            actionBtn.addThemeVariants(ButtonVariant.LUMO_SMALL,
                isAvailable ? ButtonVariant.LUMO_SUCCESS : ButtonVariant.LUMO_ERROR);
            actionBtn.getStyle().set("cursor", "pointer");

            HorizontalLayout header = new HorizontalLayout(badge, nameSpan, price);
            header.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
            header.setSpacing(true);
            header.setPadding(false);

            HorizontalLayout footer = new HorizontalLayout(desc, actionBtn);
            footer.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
            footer.setWidthFull();
            footer.setJustifyContentMode(com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode.BETWEEN);

            add(header, footer);
        }

        private String getCategoryColor(String category) {
            return switch (category) {
                case "Safety" -> "#e74c3c";
                case "Comfort" -> "#2980b9";
                case "Technology" -> "#8e44ad";
                case "Sport" -> "#e67e22";
                case "Convenience" -> "#27ae60";
                default -> "#7f8c8d";
            };
        }
    }
}
