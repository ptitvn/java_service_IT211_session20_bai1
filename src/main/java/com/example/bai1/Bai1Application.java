package com.example.bai1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class Bai1Application {

    public static void main(String[] args) {
        System.out.println(new BCryptPasswordEncoder().encode("password123"));
        SpringApplication.run(Bai1Application.class, args);
    }
}