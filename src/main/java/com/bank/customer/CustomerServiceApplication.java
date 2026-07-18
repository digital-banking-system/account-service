package com.bank.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CustomerServiceApplication {

	public static void main(String[] args) {
		// ✅ Force JVM timezone before Spring Boot starts
		System.setProperty("user.timezone", "Asia/Kolkata");

		SpringApplication.run(CustomerServiceApplication.class, args);
	}
}
