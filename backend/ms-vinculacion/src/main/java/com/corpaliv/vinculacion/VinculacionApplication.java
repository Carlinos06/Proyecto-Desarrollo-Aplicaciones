package com.corpaliv.vinculacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.corpaliv")
public class VinculacionApplication {

    public static void main(String[] args) {
        SpringApplication.run(VinculacionApplication.class, args);
    }
}
