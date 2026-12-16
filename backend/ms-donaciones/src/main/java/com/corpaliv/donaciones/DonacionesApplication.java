package com.corpaliv.donaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.corpaliv")
public class DonacionesApplication {

    public static void main(String[] args) {
        SpringApplication.run(DonacionesApplication.class, args);
    }
}
