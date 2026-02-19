package com.coworking;

import com.coworking.model.entity.User;
import com.coworking.model.enums.Role;
import com.coworking.repository.jpa.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.TimeZone;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.coworking.repository.jpa")
@EnableMongoRepositories(basePackages = "com.coworking.repository.mongo")
@EnableAsync
public class SmartCoworkingApplication {
	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(SmartCoworkingApplication.class, args);
	}
}
