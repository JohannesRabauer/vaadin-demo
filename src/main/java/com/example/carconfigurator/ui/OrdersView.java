package com.example.carconfigurator.ui;

import com.example.carconfigurator.domain.CarOrder;
import com.example.carconfigurator.domain.CarOrderRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "orders", layout = MainLayout.class)
@PageTitle("My Orders – Car Configurator")
public class OrdersView extends VerticalLayout {

    private final CarOrderRepository orderRepository;

    public OrdersView(CarOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("My Orders"));

        List<CarOrder> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            add(new Span("No orders placed yet. Configure your car to get started!"));
            return;
        }

        Grid<CarOrder> grid = new Grid<>(CarOrder.class, false);
        grid.addColumn(CarOrder::getOrderNumber).setHeader("Order #").setAutoWidth(true);
        grid.addColumn(o -> o.getCarModel().getName()).setHeader("Model").setAutoWidth(true);
        grid.addColumn(CarOrder::getVariant).setHeader("Variant").setAutoWidth(true);
        grid.addColumn(o -> o.getColor().getName()).setHeader("Color").setAutoWidth(true);
        grid.addColumn(CarOrder::getEngineType).setHeader("Engine").setAutoWidth(true);
        grid.addColumn(o -> String.format("€%,.2f", o.getTotalPrice())).setHeader("Total Price").setAutoWidth(true);
        grid.addColumn(o -> o.getOrderedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")))
                .setHeader("Ordered At").setAutoWidth(true);

        grid.setItems(orders);
        grid.setHeightFull();
        addAndExpand(grid);
    }
}
