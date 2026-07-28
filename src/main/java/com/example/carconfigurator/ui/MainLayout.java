package com.example.carconfigurator.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.RouterLayout;

@com.vaadin.flow.router.Layout
public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("🚗 Car Configurator");
        logo.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        DrawerToggle toggle = new DrawerToggle();

        HorizontalLayout header = new HorizontalLayout(toggle, logo);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidth("100%");
        header.addClassNames("py-0", "px-m");

        addToNavbar(true, header);
    }

    private void createDrawer() {
        SideNav nav = new SideNav();
        nav.setWidthFull();

        SideNavItem configuratorItem = new SideNavItem(
                "Car Configurator",
                ConfiguratorWizardView.class,
                VaadinIcon.CAR.create());

        SideNavItem ordersItem = new SideNavItem(
                "My Orders",
                OrdersView.class,
                VaadinIcon.LIST.create());

        nav.addItem(configuratorItem, ordersItem);

        Span appName = new Span("Visual Car Configurator");
        appName.getStyle()
                .set("font-weight", "600")
                .set("font-size", "var(--lumo-font-size-m)")
                .set("padding", "var(--lumo-space-m)");

        com.vaadin.flow.component.orderedlayout.VerticalLayout drawerContent =
                new com.vaadin.flow.component.orderedlayout.VerticalLayout(appName, nav);
        drawerContent.setSizeFull();
        drawerContent.setPadding(false);
        drawerContent.setSpacing(false);

        addToDrawer(drawerContent);
    }
}
