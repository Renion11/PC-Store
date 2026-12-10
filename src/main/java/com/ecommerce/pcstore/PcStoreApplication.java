package com.ecommerce.pcstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = "com.ecommerce.pcstore.model")
public class PcStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(PcStoreApplication.class, args);
    }
}