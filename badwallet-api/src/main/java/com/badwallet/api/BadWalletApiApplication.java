package com.badwallet.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class BadWalletApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BadWalletApiApplication.class, args);
    }
}
