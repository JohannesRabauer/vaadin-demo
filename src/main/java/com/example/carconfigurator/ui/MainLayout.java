package com.example.carconfigurator.ui;

import com.example.carconfigurator.ui.view.ColorView;
import com.example.carconfigurator.ui.view.EngineTransmissionView;
import com.example.carconfigurator.ui.view.EquipmentView;
import com.example.carconfigurator.ui.view.InteriorView;
import com.example.carconfigurator.ui.view.ModelVariantView;
import com.example.carconfigurator.ui.view.SummaryView;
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
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Main application shell: an {@link AppLayout} with a top navbar (title + drawer toggle)
 * and a side drawer containing vertical {@link Tabs} for navigating the wizard steps.
 */
public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);

        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Car Configurator");
        title.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE);

        HorizontalLayout header = new HorizontalLayout(toggle, title);
        header.addClassNames(LumoUtility.AlignItems.CENTER, LumoUtility.Padding.Horizontal.MEDIUM);
        addToNavbar(header);

        Tabs tabs = new Tabs();
        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        tabs.addClassNames(LumoUtility.Width.FULL);
        tabs.add(
                createTab("Model & Variant", VaadinIcon.CAR, ModelVariantView.class),
                createTab("Engine & Transmission", VaadinIcon.COGS, EngineTransmissionView.class),
                createTab("Color", VaadinIcon.PAINTBRUSH, ColorView.class),
                createTab("Equipment", VaadinIcon.PACKAGE, EquipmentView.class),
                createTab("Interior", VaadinIcon.HOME, InteriorView.class),
                createTab("Summary & Order", VaadinIcon.CLIPBOARD_CHECK, SummaryView.class));
        addToDrawer(tabs);
    }

    private Tab createTab(String label, VaadinIcon icon, Class<? extends com.vaadin.flow.component.Component> navigationTarget) {
        RouterLink link = new RouterLink();
        link.add(new Icon(icon));
        link.add(new com.vaadin.flow.component.html.Span(" " + label));
        link.setRoute(navigationTarget);
        link.addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.CENTER, LumoUtility.Gap.SMALL,
                LumoUtility.Padding.SMALL);
        Tab tab = new Tab(link);
        return tab;
    }
}
