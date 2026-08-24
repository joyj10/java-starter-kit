package com.example.starterkit;

import org.springframework.boot.SpringApplication;

public class TestStarterKitApplication {

    public static void main(String[] args) {
        SpringApplication.from(StarterKitApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
