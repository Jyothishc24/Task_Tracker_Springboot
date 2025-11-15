package com.example.tasktracker_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.TaskServices;
import com.example.AppExceptions;
import com.example.AppExceptions.DuplicateTaskExceptions;
import com.example.AppExceptions.TaskNotFoundException;
import com.example.tasktracker_service.Entity.TaskEntity;
import com.example.tasktracker_service.serviceblock.TaskServiceImpl;
import com.example.Task;

@RestController
@RequestMapping("/tasks")
public class TaskController {
	private final TaskServiceImpl taskServices;
	
	public TaskController(TaskServiceImpl taskServices) {
		this.taskServices = taskServices;
	}
	
	@GetMapping("/{task_id}")
	public Object geTaskById(@PathVariable("task_id") int task_id) throws TaskNotFoundException {
			return taskServices.getTaskById(task_id);
		
	}
	
	@PostMapping
	public String addTask(@RequestBody TaskEntity task) throws DuplicateTaskExceptions {
		taskServices.addTask(task);
		return "Added";
	}
	
	@GetMapping
	public List<TaskEntity> getAllTasks(){
		return taskServices.getAllTasks();
	}
	
	@GetMapping("/pending")
	public void getPendingTasks() {
		taskServices.getPendingTasks();
	}
	
	@PutMapping("/{id}/{title}/{description}/{completed}")
	public String updateTask(@PathVariable("task_id") int task_id,
            @PathVariable("title") String title,
            @PathVariable("description") String description,
            @PathVariable("completed") Boolean completed) throws AppExceptions {
		taskServices.updateTask(task_id, title, description, completed);
		return "Updated";
	}
	
	@DeleteMapping("/{task_id}")
	public String deleteTask(@PathVariable("task_id") int task_id) throws TaskNotFoundException {
		taskServices.deleteTask(task_id);
		return "Removed";
	}
	
	

}
