package com.example.carconfigurator;

import com.vaadin.flow.component.page.AppShellConfigurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarConfiguratorApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(CarConfiguratorApplication.class, args);
    }
}
