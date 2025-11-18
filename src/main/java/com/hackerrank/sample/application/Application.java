package com.hackerrank.sample.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.hackerrank.sample.infrastructure.repository.common.relational")
@EntityScan(basePackages = "com.hackerrank.sample.infrastructure.repository")
@ComponentScan(basePackages = {
        "com.hackerrank.sample.application",
        "com.hackerrank.sample.domain",
        "com.hackerrank.sample.infrastructure",
        "com.hackerrank.sample.presentation",
})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
