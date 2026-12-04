package com.Team9.HospitalManagementSystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
		"com.Team9",
		"com.careflow.hospital"
})
@EntityScan(basePackages = {
		"com.Team9",
		"com.careflow.hospital"
})
@EnableJpaRepositories(basePackages = {
		"com.Team9",
		"com.careflow.hospital"
})
public class HospitalManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(
				HospitalManagementSystemApplication.class, args);
	}
}