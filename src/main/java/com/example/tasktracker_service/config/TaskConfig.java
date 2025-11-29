package com.example.tasktracker_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.TaskServices;

@Configuration
public class TaskConfig {
	@Bean
	public TaskServices taskServices() {
		return new TaskServices();
	}

}
