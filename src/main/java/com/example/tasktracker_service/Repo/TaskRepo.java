package com.example.tasktracker_service.Repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tasktracker_service.Entity.TaskEntity;

public interface TaskRepo extends JpaRepository<TaskEntity, Integer> {
	TaskEntity findByTitleAndUserUserId(String title, int userId);
	TaskEntity findByIdAndUserUserId(int id, int userId);
	List<TaskEntity> findAllByUserUserId(int userId);
}
