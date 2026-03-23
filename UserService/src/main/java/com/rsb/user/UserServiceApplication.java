package com.rsb.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//Use scanBasePackages to pick shared-core beans
@SpringBootApplication(scanBasePackages = "com.rsb")
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

}
