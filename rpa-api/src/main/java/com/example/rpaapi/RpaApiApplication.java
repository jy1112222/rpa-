package com.example.rpaapi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@ComponentScan(basePackages = {"com.example.rpaapi", "com.example.rpacore"})
@MapperScan("com.example.rpacore.mapper")
@EnableAsync
public class RpaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RpaApiApplication.class, args);

    }

}
