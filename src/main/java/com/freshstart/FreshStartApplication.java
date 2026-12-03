package com.freshstart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FreshStartApplication {

    public static void main(String[] args) {
        SpringApplication.run(FreshStartApplication.class, args);
    }
}
