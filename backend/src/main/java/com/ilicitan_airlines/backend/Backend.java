package com.ilicitan_airlines.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class Backend {
    static void main(String[] args) {
        SpringApplication.run(Backend.class, args);
    }
}