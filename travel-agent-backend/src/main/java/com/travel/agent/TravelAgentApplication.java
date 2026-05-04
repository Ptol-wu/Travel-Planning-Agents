package com.travel.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TravelAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelAgentApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Travel Planning Agent System Started! ");
        System.out.println("  http://localhost:8080/api              ");
        System.out.println("========================================");
    }
}
