package com.example.carconfigurator.ui.wizard.steps;

import com.example.carconfigurator.domain.CarEquipment;
import com.example.carconfigurator.repository.CarEquipmentRepository;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * Step 4: drag optional equipment packages from the "Available" column into
 * the "Selected" column (and back) to build the final package list.
 */
public class EquipmentStep extends AbstractWizardStep {

    private final List<CarEquipment> allEquipment;
    private final VerticalLayout availableColumn = new VerticalLayout();
    private final VerticalLayout selectedColumn = new VerticalLayout();

    public EquipmentStep(CarConfigurationState state, CarEquipmentRepository equipmentRepository) {
        super(state);
        this.allEquipment = equipmentRepository.findAll();

        H3 heading = new H3("Optional equipment");
        Paragraph info = new Paragraph("Drag packages between the columns to add or remove them from your build.");

        availableColumn.setWidthFull();
        availableColumn.setMinHeight("320px");
        selectedColumn.setWidthFull();
        selectedColumn.setMinHeight("320px");
        styleColumn(availableColumn);
        styleColumn(selectedColumn);

        VerticalLayout availableWrapper = columnWrapper("Available packages", availableColumn);
        VerticalLayout selectedWrapper = columnWrapper("Selected packages", selectedColumn);

        DropTarget<VerticalLayout> availableDrop = DropTarget.create(availableColumn);
        availableDrop.addDropListener(event -> event.getDragData()
                .filter(CarEquipment.class::isInstance)
                .map(CarEquipment.class::cast)
                .ifPresent(equipment -> {
                    state.getSelectedEquipment().remove(equipment);
                    refreshColumns();
                }));

        DropTarget<VerticalLayout> selectedDrop = DropTarget.create(selectedColumn);
        selectedDrop.addDropListener(event -> event.getDragData()
                .filter(CarEquipment.class::isInstance)
                .map(CarEquipment.class::cast)
                .ifPresent(equipment -> {
                    state.getSelectedEquipment().add(equipment);
                    refreshColumns();
                }));

        HorizontalLayout columns = new HorizontalLayout(availableWrapper, selectedWrapper);
        columns.setWidthFull();
        columns.setSpacing(true);

        add(heading, info, columns);
        refreshColumns();
    }

    private VerticalLayout columnWrapper(String title, VerticalLayout column) {
        H4 columnTitle = new H4(title);
        columnTitle.getStyle().set("margin-top", "0");
        VerticalLayout wrapper = new VerticalLayout(columnTitle, column);
        wrapper.setPadding(false);
        wrapper.setSpacing(false);
        wrapper.setWidth("50%");
        return wrapper;
    }

    private void styleColumn(VerticalLayout column) {
        column.getStyle()
                .set("border", "2px dashed var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-contrast-5pct)");
        column.setPadding(true);
        column.setSpacing(true);
    }

    private void refreshColumns() {
        availableColumn.removeAll();
        selectedColumn.removeAll();

        List<CarEquipment> selected = new ArrayList<>(state.getSelectedEquipment());
        for (CarEquipment equipment : allEquipment) {
            if (!selected.contains(equipment)) {
                availableColumn.add(createCard(equipment));
            }
        }
        if (availableColumn.getComponentCount() == 0) {
            availableColumn.add(placeholder("All packages selected"));
        }

        for (CarEquipment equipment : selected) {
            selectedColumn.add(createCard(equipment));
        }
        if (selectedColumn.getComponentCount() == 0) {
            selectedColumn.add(placeholder("Drag packages here"));
        }
    }

    private Span placeholder(String text) {
        Span span = new Span(text);
        span.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-style", "italic");
        return span;
    }

    private Component createCard(CarEquipment equipment) {
        Div card = new Div();
        card.addClassNames(LumoUtility.Padding.SMALL, LumoUtility.BorderRadius.MEDIUM);
        card.getStyle()
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("box-shadow", "0 1px 2px rgba(0,0,0,0.15)")
                .set("cursor", "grab")
                .set("margin-bottom", "8px");

        Span name = new Span(equipment.getName());
        name.getStyle().set("font-weight", "600").set("display", "block");

        Span badge = new Span(equipment.getCategory());
        badge.getElement().getThemeList().add("badge small contrast");

        Span price = new Span("+$" + equipment.getPriceDelta().toBigInteger());
        price.getStyle().set("float", "right").set("color", "var(--lumo-primary-text-color)");

        HorizontalLayout meta = new HorizontalLayout(badge, price);
        meta.setWidthFull();
        meta.setJustifyContentMode(com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode.BETWEEN);
        meta.setPadding(false);

        VerticalLayout content = new VerticalLayout(name, meta);
        content.setPadding(false);
        content.setSpacing(false);
        card.add(content);

        DragSource<Div> dragSource = DragSource.create(card);
        dragSource.setDragData(equipment);

        return card;
    }

    @Override
    public String getStepTitle() {
        return "Equipment";
    }

    @Override
    public void onEnter() {
        refreshColumns();
    }
}
