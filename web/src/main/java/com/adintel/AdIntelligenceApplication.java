package com.adintel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AdIntelligenceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AdIntelligenceApplication.class, args);
    }
}
