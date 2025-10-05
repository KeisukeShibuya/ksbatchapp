package com.ks.batch.app.ksbatchapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KsbatchappApplication {

    public static void main(String[] args) {
        SpringApplication.run(KsbatchappApplication.class, args);
    }

}
