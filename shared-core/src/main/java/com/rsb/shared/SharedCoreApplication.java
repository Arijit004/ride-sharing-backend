package com.rsb.shared;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.rsb")
public class SharedCoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(SharedCoreApplication.class, args);
	}

}
