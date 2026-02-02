package com.example.imrrp_back_end;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ImrrpBackEndApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImrrpBackEndApplication.class, args);
    }

}
