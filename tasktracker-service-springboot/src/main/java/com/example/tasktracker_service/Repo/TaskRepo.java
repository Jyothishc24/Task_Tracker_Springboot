package com.example.tasktracker_service.Repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tasktracker_service.Entity.TaskEntity;

public interface TaskRepo extends JpaRepository<TaskEntity, Integer> {
	TaskEntity findByTitle(String title);
}
