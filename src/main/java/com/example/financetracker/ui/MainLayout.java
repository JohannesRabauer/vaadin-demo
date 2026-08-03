package com.example.financetracker.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * The main application shell providing navigation between the available views.
 */
public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Personal Finance Tracker");
        title.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.MEDIUM);

        HorizontalLayout header = new HorizontalLayout(toggle, title);
        header.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        addToNavbar(header);

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("History", HistoryView.class, com.vaadin.flow.component.icon.VaadinIcon.TABLE.create()));
        nav.addItem(new SideNavItem("Balance Over Time", BalanceChartView.class,
                com.vaadin.flow.component.icon.VaadinIcon.CHART_LINE.create()));
        addToDrawer(nav);
    }
}
