package com.example.carconfigurator.ui.steps;

import com.example.carconfigurator.domain.Equipment;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.ui.ConfiguratorState;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropEffect;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.dnd.EffectAllowed;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class EquipmentStep extends VerticalLayout {

    private final ConfiguratorState state;
    private final VerticalLayout availablePanel;
    private final VerticalLayout selectedPanel;

    /** Tracks which Equipment each card Div represents across panel moves. */
    private final Map<Div, Equipment> cardData = new IdentityHashMap<>();

    public EquipmentStep(CarConfiguratorService service, ConfiguratorState state) {
        this.state = state;
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        add(new H3("Step 4 — Optional Equipment"));
        add(new Paragraph("Drag packages from the left column into the right column to add them to your car."));

        List<Equipment> allEquipment = service.getAllEquipment();

        // Partition into available vs already selected
        List<Equipment> initialAvailable = new ArrayList<>();
        List<Equipment> initialSelected = new ArrayList<>(state.getSelectedEquipment());

        for (Equipment e : allEquipment) {
            if (!initialSelected.contains(e)) {
                initialAvailable.add(e);
            }
        }

        // --- Available Panel ---
        availablePanel = new VerticalLayout();
        availablePanel.setPadding(true);
        availablePanel.setSpacing(true);
        availablePanel.getStyle()
                .set("border", "2px dashed var(--lumo-contrast-30pct)")
                .set("border-radius", "8px")
                .set("min-height", "300px")
                .set("background", "var(--lumo-contrast-5pct)");

        H4 availTitle = new H4("Available Packages");
        availTitle.getStyle().set("margin", "0 0 8px 0");
        availablePanel.add(availTitle);

        // --- Selected Panel ---
        selectedPanel = new VerticalLayout();
        selectedPanel.setPadding(true);
        selectedPanel.setSpacing(true);
        selectedPanel.getStyle()
                .set("border", "2px dashed var(--lumo-primary-color)")
                .set("border-radius", "8px")
                .set("min-height", "300px")
                .set("background", "var(--lumo-primary-color-10pct)");

        H4 selTitle = new H4("Selected Packages");
        selTitle.getStyle().set("margin", "0 0 8px 0");
        selectedPanel.add(selTitle);

        // Populate initial items
        for (Equipment e : initialAvailable) {
            Div card = createEquipmentCard(e);
            availablePanel.add(card);
        }
        for (Equipment e : initialSelected) {
            Div card = createEquipmentCard(e);
            selectedPanel.add(card);
        }

        // Make selectedPanel a drop target for cards dragged from available
        makeDropTarget(selectedPanel, true);
        // Make availablePanel a drop target for cards dragged back from selected
        makeDropTarget(availablePanel, false);

        HorizontalLayout panels = new HorizontalLayout(availablePanel, selectedPanel);
        panels.setWidthFull();
        panels.setFlexGrow(1, availablePanel, selectedPanel);
        addAndExpand(panels);
    }

    private Div createEquipmentCard(Equipment equipment) {
        Div card = new Div();
        card.getStyle()
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "6px")
                .set("padding", "8px 12px")
                .set("cursor", "grab")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        Span nameLabel = new Span(equipment.getName());
        nameLabel.getStyle().set("font-weight", "600").set("display", "block");

        // Category badge
        Span badge = new Span(equipment.getCategory());
        badge.getStyle()
                .set("display", "inline-block")
                .set("background", categoryColor(equipment.getCategory()))
                .set("color", "white")
                .set("border-radius", "12px")
                .set("padding", "1px 8px")
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("margin-right", "8px");

        Span priceLabel = new Span("+€" + equipment.getPriceDelta().toPlainString());
        priceLabel.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-success-text-color)");

        Div meta = new Div(badge, priceLabel);
        card.add(nameLabel, meta);

        // Track the card → equipment association
        cardData.put(card, equipment);

        // Enable drag
        DragSource<Div> dragSource = DragSource.create(card);
        dragSource.setEffectAllowed(EffectAllowed.MOVE);
        dragSource.setDragData(equipment);

        dragSource.addDragStartListener(e -> card.getStyle().set("opacity", "0.5"));
        dragSource.addDragEndListener(e -> card.getStyle().set("opacity", "1"));

        return card;
    }

    private void makeDropTarget(VerticalLayout panel, boolean isSelectedPanel) {
        DropTarget<VerticalLayout> dropTarget = DropTarget.create(panel);
        dropTarget.setDropEffect(DropEffect.MOVE);
        dropTarget.setActive(true);

        dropTarget.addDropListener(event -> {
            event.getDragData().ifPresent(data -> {
                if (data instanceof Equipment equipment) {
                    // Remove card from its current parent panel
                    event.getDragSourceComponent().ifPresent(comp -> {
                        comp.getParent().ifPresent(parent -> {
                            if (parent instanceof VerticalLayout sourceLayout) {
                                sourceLayout.remove(comp);
                            }
                        });
                    });

                    // Create a fresh card for the target panel
                    Div newCard = createEquipmentCard(equipment);
                    panel.add(newCard);

                    // Update state
                    syncState();
                }
            });
        });
    }

    private void syncState() {
        List<Equipment> selected = new ArrayList<>();
        selectedPanel.getChildren()
                .filter(c -> c instanceof Div)
                .forEach(c -> {
                    Equipment e = cardData.get((Div) c);
                    if (e != null) selected.add(e);
                });
        state.setSelectedEquipment(selected);
    }

    private String categoryColor(String category) {
        return switch (category) {
            case "Safety"     -> "#2e86de";
            case "Comfort"    -> "#8e44ad";
            case "Technology" -> "#27ae60";
            case "Exterior"   -> "#d35400";
            default           -> "#7f8c8d";
        };
    }

    public boolean isValid() {
        return true; // equipment is optional
    }
}
