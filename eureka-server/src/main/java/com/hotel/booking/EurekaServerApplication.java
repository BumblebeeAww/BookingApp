package com.hotel.booking;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        System.out.println("Starting Eureka Server...");
        SpringApplication.run(EurekaServerApplication.class, args);
    }

    @Bean
    public CommandLineRunner checkPort() {
        return args -> {
            System.out.println("Eureka Server started on port 8761");
            System.out.println("Access at: http://localhost:8761");
        };
    }
}