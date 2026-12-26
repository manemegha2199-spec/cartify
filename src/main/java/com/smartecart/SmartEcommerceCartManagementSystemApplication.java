package com.smartecart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartEcommerceCartManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartEcommerceCartManagementSystemApplication.class, args);
		System .out .println("this my cartify application");
	}

}
