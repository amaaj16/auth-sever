package com.softwhere.authseversartt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableMongoRepositories
public class AuthSeverSarttApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthSeverSarttApplication.class, args);
    }

}
