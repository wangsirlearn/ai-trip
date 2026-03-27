package com.trip.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.trip.*.mapper")
@ComponentScan("com.trip")
public class TripUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(TripUserApplication.class, args);
    }
}
