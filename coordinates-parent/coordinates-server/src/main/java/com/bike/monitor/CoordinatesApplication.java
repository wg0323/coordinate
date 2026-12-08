package com.bike.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CoordinatesApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoordinatesApplication.class, args);
    }
}
