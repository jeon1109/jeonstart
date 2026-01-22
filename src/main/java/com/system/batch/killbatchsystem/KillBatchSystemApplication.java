package com.system.batch.killbatchsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication(scanBasePackages = "com.system.batch")
public class KillBatchSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(KillBatchSystemApplication.class, args);
    }

}
