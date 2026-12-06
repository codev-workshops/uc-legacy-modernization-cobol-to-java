package com.carddemo.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CardDemoAccountApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardDemoAccountApplication.class, args);
    }
}
