package com.vivascruz.nexotracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class NexotrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexotrackerApplication.class, args);
    }
}
