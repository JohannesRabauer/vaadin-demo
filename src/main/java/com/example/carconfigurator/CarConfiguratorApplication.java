package com.example.carconfigurator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.component.page.AppShellConfigurator;

@SpringBootApplication
public class CarConfiguratorApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(CarConfiguratorApplication.class, args);
    }
}
