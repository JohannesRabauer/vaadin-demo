package com.example.carconfigurator.ui;

import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.RouterLayout;
import org.springframework.beans.factory.annotation.Autowired;

public class MainLayout extends AppLayout implements RouterLayout {

    private final WizardState wizardState;

    @Autowired
    public MainLayout(WizardState wizardState) {
        this.wizardState = wizardState;
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("Veloce Configurator");
        logo.getStyle()
            .set("font-size", "var(--lumo-font-size-l)")
            .set("margin", "0");

        DrawerToggle toggle = new DrawerToggle();
        HorizontalLayout header = new HorizontalLayout(toggle, logo);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.setPadding(false);
        header.setSpacing(true);

        addToNavbar(true, header);
    }

    private void createDrawer() {
        SideNav nav = new SideNav();
        nav.setWidthFull();

        SideNavItem step1 = new SideNavItem("1. Model & Variant",
                ModelVariantView.class, VaadinIcon.CAR.create());
        SideNavItem step2 = new SideNavItem("2. Engine & Transmission",
                EngineTransmissionView.class, VaadinIcon.BOLT.create());
        SideNavItem step3 = new SideNavItem("3. Color",
                ColorPickerView.class, VaadinIcon.PAINT_ROLL.create());
        SideNavItem step4 = new SideNavItem("4. Equipment",
                EquipmentView.class, VaadinIcon.TOOLS.create());
        SideNavItem step5 = new SideNavItem("5. Interior",
                InteriorView.class, VaadinIcon.STAR.create());
        SideNavItem step6 = new SideNavItem("6. Summary & Order",
                SummaryView.class, VaadinIcon.CHECK_CIRCLE.create());

        nav.addItem(step1, step2, step3, step4, step5, step6);

        VerticalLayout drawerContent = new VerticalLayout(nav);
        drawerContent.setPadding(true);
        drawerContent.setSpacing(false);
        drawerContent.setSizeFull();

        addToDrawer(drawerContent);
    }
}
