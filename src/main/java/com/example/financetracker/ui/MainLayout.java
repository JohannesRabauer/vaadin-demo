package com.example.financetracker.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

public class MainLayout extends AppLayout {

    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Finance Tracker");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        SideNav nav = new SideNav();
        SideNavItem historyItem = new SideNavItem("History", HistoryView.class);
        historyItem.setPrefixComponent(new Span("📋"));
        SideNavItem chartItem = new SideNavItem("Balance Chart", ChartView.class);
        chartItem.setPrefixComponent(new Span("📈"));

        nav.addItem(historyItem, chartItem);

        addToDrawer(nav);
        addToNavbar(toggle, title);
    }
}
