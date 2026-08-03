package com.example.carconfigurator.ui.view;

import java.util.ArrayList;
import java.util.List;

import com.example.carconfigurator.entity.Equipment;
import com.example.carconfigurator.repository.EquipmentRepository;
import com.example.carconfigurator.ui.CarConfiguration;
import com.example.carconfigurator.ui.MainLayout;
import com.example.carconfigurator.ui.WizardProgress;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Wizard step 4: choose optional equipment packages using a drag-and-drop dual list.
 * Items are dragged from the "Available" column into the "Selected" column (or back).
 */
@Route(value = "equipment", layout = MainLayout.class)
@PageTitle("Equipment | Car Configurator")
public class EquipmentView extends VerticalLayout implements BeforeEnterObserver {

    private final CarConfiguration configuration;
    private final List<Equipment> allEquipment;
    private final VerticalLayout availableColumn = new VerticalLayout();
    private final VerticalLayout selectedColumn = new VerticalLayout();

    public EquipmentView(CarConfiguration configuration, EquipmentRepository equipmentRepository) {
        this.configuration = configuration;
        this.allEquipment = equipmentRepository.findAll();
        setSizeFull();
        setSpacing(false);
        setPadding(false);

        add(new WizardProgress(3));

        VerticalLayout content = new VerticalLayout();
        content.setMaxWidth("1000px");
        content.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.Padding.LARGE);

        H2 heading = new H2("Optional equipment");
        Paragraph intro = new Paragraph("Drag packages from Available into Selected to add them to your build.");

        HorizontalLayout columns = new HorizontalLayout();
        columns.setWidthFull();
        columns.setSpacing(true);

        columns.add(buildColumn("Available", availableColumn, false), buildColumn("Selected", selectedColumn, true));
        columns.setFlexGrow(1, columns.getComponentAt(0));
        columns.setFlexGrow(1, columns.getComponentAt(1));

        Button back = new Button("Back", event -> getUI().ifPresent(ui -> ui.navigate(ColorView.class)));
        Button next = new Button("Next: Interior", event -> getUI().ifPresent(ui -> ui.navigate(InteriorView.class)));
        next.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout nav = new HorizontalLayout(back, next);
        nav.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        nav.setWidthFull();
        nav.addClassNames(LumoUtility.Margin.Top.LARGE);

        content.add(heading, intro, columns, nav);
        add(content);

        refreshColumns();
    }

    private Component buildColumn(String title, VerticalLayout column, boolean isSelectedColumn) {
        VerticalLayout wrapper = new VerticalLayout();
        wrapper.setPadding(false);
        wrapper.setSpacing(false);
        wrapper.addClassNames(LumoUtility.Background.CONTRAST_5, LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.MEDIUM);
        wrapper.setWidthFull();

        H4 columnTitle = new H4(title);
        columnTitle.addClassNames(LumoUtility.Margin.Bottom.SMALL);

        column.setPadding(false);
        column.setSpacing(true);
        column.setMinHeight("320px");
        column.setWidthFull();

        DropTarget<VerticalLayout> dropTarget = DropTarget.create(column);
        dropTarget.setActive(true);
        dropTarget.addDropListener(event -> event.getDragSourceComponent().ifPresent(source -> {
            Long equipmentId = (Long) com.vaadin.flow.component.ComponentUtil.getData(source, "equipmentId");
            Equipment equipment = allEquipment.stream().filter(e -> e.getId().equals(equipmentId)).findFirst()
                    .orElse(null);
            if (equipment == null) {
                return;
            }
            if (isSelectedColumn) {
                configuration.getSelectedEquipment().add(equipment);
            } else {
                configuration.getSelectedEquipment().remove(equipment);
            }
            refreshColumns();
        }));

        wrapper.add(columnTitle, column);
        return wrapper;
    }

    private void refreshColumns() {
        availableColumn.removeAll();
        selectedColumn.removeAll();

        List<Equipment> selected = new ArrayList<>(configuration.getSelectedEquipment());
        List<Equipment> available = allEquipment.stream().filter(e -> !configuration.getSelectedEquipment().contains(e))
                .toList();

        available.forEach(e -> availableColumn.add(createCard(e)));
        selected.forEach(e -> selectedColumn.add(createCard(e)));

        if (available.isEmpty()) {
            availableColumn.add(placeholder("All equipment selected"));
        }
        if (selected.isEmpty()) {
            selectedColumn.add(placeholder("Drag items here to add them"));
        }
    }

    private Component placeholder(String text) {
        Span span = new Span(text);
        span.getStyle().set("color", "var(--lumo-secondary-text-color)");
        span.getStyle().set("font-style", "italic");
        span.getStyle().set("font-size", "0.85rem");
        return span;
    }

    private Component createCard(Equipment equipment) {
        Div card = new Div();
        card.addClassNames(LumoUtility.Background.BASE, LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.Padding.SMALL, LumoUtility.BoxShadow.SMALL);
        card.getStyle().set("cursor", "grab");
        card.setWidthFull();

        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        VerticalLayout textLayout = new VerticalLayout();
        textLayout.setPadding(false);
        textLayout.setSpacing(false);

        Span name = new Span(equipment.getName());
        name.getStyle().set("font-weight", "600");

        Span badge = new Span(equipment.getCategory());
        badge.getElement().getThemeList().add("badge");
        badge.getStyle().set("margin-top", "2px");

        textLayout.add(name, badge);

        Span price = new Span("+$" + equipment.getPriceDelta().toPlainString());
        price.getStyle().set("font-weight", "600");
        price.getStyle().set("color", "var(--lumo-primary-text-color)");

        row.add(textLayout, price);
        card.add(row);

        DragSource<Div> dragSource = DragSource.create(card);
        dragSource.setDraggable(true);
        com.vaadin.flow.component.ComponentUtil.setData(card, "equipmentId", equipment.getId());

        return card;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        refreshColumns();
    }
}
