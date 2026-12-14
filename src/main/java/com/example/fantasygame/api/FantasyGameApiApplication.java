package com.example.fantasygame.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the REST API. Spring stays in the infrastructure layer: domain and use cases are plain Java. */
@SpringBootApplication
public class FantasyGameApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(FantasyGameApiApplication.class, args);
    }
}
