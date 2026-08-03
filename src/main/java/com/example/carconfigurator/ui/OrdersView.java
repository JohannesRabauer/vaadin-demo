package com.example.carconfigurator.ui;

import com.example.carconfigurator.domain.CarEquipment;
import com.example.carconfigurator.domain.CarOrder;
import com.example.carconfigurator.repository.CarOrderRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.LocalDateTimeRenderer;
import com.vaadin.flow.data.renderer.NumberRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Read-only listing of all car orders placed so far, persisted via
 * {@link CarOrderRepository}.
 */
@Route(value = "orders", layout = MainLayout.class)
@PageTitle("Placed Orders")
public class OrdersView extends VerticalLayout {

    public OrdersView(CarOrderRepository orderRepository) {
        setSizeFull();
        setPadding(true);

        H2 heading = new H2("Placed Orders");
        Paragraph info = new Paragraph("All car orders that have been placed through the configurator.");

        Grid<CarOrder> grid = new Grid<>(CarOrder.class, false);
        grid.addColumn(order -> "#" + order.getId()).setHeader("Order").setAutoWidth(true);
        grid.addColumn(order -> order.getModel() != null ? order.getModel().getName() : "-")
                .setHeader("Model").setAutoWidth(true);
        grid.addColumn(order -> order.getVariant() != null ? order.getVariant().getLabel() : "-")
                .setHeader("Variant").setAutoWidth(true);
        grid.addColumn(order -> order.getColor() != null ? order.getColor().getName() : "-")
                .setHeader("Color").setAutoWidth(true);
        grid.addColumn(order -> order.getEngine() != null ? order.getEngine().getLabel() : "-")
                .setHeader("Engine").setAutoWidth(true);
        grid.addColumn(order -> order.getEquipment().stream()
                        .map(CarEquipment::getName)
                        .collect(Collectors.joining(", ")))
                .setHeader("Equipment").setFlexGrow(1);
        grid.addColumn(new NumberRenderer<>(CarOrder::getTotalPrice, createPriceFormat()))
                .setHeader("Total price").setAutoWidth(true);
        grid.addColumn(new LocalDateTimeRenderer<>(CarOrder::getOrderDate,
                        () -> DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .setHeader("Placed at").setAutoWidth(true);

        grid.setItems(orderRepository.findAll());
        grid.setSizeFull();

        add(heading, info, grid);
        setFlexGrow(1, grid);
    }

    private static java.text.NumberFormat createPriceFormat() {
        java.text.NumberFormat format = java.text.NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(0);
        return format;
    }
}
