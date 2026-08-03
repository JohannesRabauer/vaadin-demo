package com.example.carconfigurator.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;

/**
 * Application shell: an {@link AppLayout} with a header and a side
 * navigation drawer built from {@link Tabs}, hosting the wizard and the
 * placed-orders views.
 */
public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();

        Icon carIcon = VaadinIcon.CAR.create();
        carIcon.getStyle().set("margin-right", "8px");
        H1 title = new H1("Visual Car Configurator");
        title.getStyle().set("font-size", "1.3em").set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(carIcon, title);
        header.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);

        addToNavbar(toggle, header);

        Tab configuratorTab = new Tab(VaadinIcon.CAR.create(), new RouterLink("Configurator", ConfiguratorView.class));
        Tab ordersTab = new Tab(VaadinIcon.CLIPBOARD_CHECK.create(), new RouterLink("Placed Orders", OrdersView.class));

        Tabs tabs = new Tabs(configuratorTab, ordersTab);
        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        tabs.setWidthFull();

        addToDrawer(tabs);
    }
}
