package com.licenseiq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LicenseIQApplication {
    public static void main(String[] args) {
        SpringApplication.run(LicenseIQApplication.class, args);
    }
}
