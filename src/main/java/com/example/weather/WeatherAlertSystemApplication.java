package com.example.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class WeatherAlertSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherAlertSystemApplication.class, args);
    }
}
