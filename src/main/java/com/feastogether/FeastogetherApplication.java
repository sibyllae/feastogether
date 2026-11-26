package com.feastogether;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Feastogether Spring Boot 應用程式入口。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class FeastogetherApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeastogetherApplication.class, args);
    }
}
