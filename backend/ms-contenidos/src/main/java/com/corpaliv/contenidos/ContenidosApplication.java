package com.corpaliv.contenidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.corpaliv")
public class ContenidosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContenidosApplication.class, args);
    }
}
