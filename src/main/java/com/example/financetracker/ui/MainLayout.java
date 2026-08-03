package com.example.financetracker.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLayout;

/** Application shell with a header and a side navigation menu. */
@Layout
public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout() {
        H1 title = new H1("Personal Finance Tracker");
        title.getStyle().set("font-size", "1.3rem").set("margin", "0");

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("History", HistoryView.class, VaadinIcon.TABLE.create()));
        nav.addItem(new SideNavItem("Balance Over Time", BalanceChartView.class, VaadinIcon.CHART_LINE.create()));

        addToDrawer(nav);
        addToNavbar(new DrawerToggle(), title);
    }
}
