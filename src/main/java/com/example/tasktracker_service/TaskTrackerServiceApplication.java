package com.example.tasktracker_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TaskTrackerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaskTrackerServiceApplication.class, args);
	}

}
