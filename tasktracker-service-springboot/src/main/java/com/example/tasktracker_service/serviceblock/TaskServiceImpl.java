package com.example.tasktracker_service.serviceblock;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.AppExceptions;
import com.example.tasktracker_service.Entity.TaskEntity;
import com.example.tasktracker_service.Entity.User;
import com.example.tasktracker_service.ExceptionHandler.GlobalExceptionHandler.UserNotFoundException;
import com.example.tasktracker_service.Repo.TaskRepo;
import com.example.tasktracker_service.Repo.UserRepo;
import com.example.AppExceptions.DuplicateTaskExceptions;
import com.example.AppExceptions.TaskNotFoundException;
@Service
@Transactional
public class TaskServiceImpl {
	
	private final TaskRepo taskrepository;
	private final UserRepo userRepository;
	
	public TaskServiceImpl(TaskRepo taskrepo, UserRepo userRepo) {
		this.taskrepository=taskrepo;
		this.userRepository=userRepo;
	}
	
	public TaskEntity addTask(TaskEntity task) throws DuplicateTaskExceptions,UserNotFoundException{
		TaskEntity taskEntity =taskrepository.findByTitle(task.getTitle());
		boolean existes=false;
		if (taskEntity != null) {
			existes=taskEntity.getTitle().equalsIgnoreCase(task.getTitle());
		}
		if(existes) {
			throw new DuplicateTaskExceptions("Task id : "+task.getId() +" already exists");
		}
		int userId=task.getUser().getUser_id();
		User existingUser=userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException("User doesn't Exist") );
		task.setUser(existingUser);
		System.out.println("Added");
		return taskrepository.save(task);
	}
	
	public List<TaskEntity> getAllTasks(){
		return taskrepository.findAll();
	}
	
	public void getPendingTasks() {
		taskrepository.findAll().stream().filter(t -> !t.isCompleted()).forEach(System.out::println);
	}
	
	public TaskEntity getTaskById(int id) throws TaskNotFoundException{
		return taskrepository.findById(id).orElseThrow(()-> new TaskNotFoundException("Didn't found given id: "+id));
	}
	
	public void updateTask(int id,String title,String description,Boolean completed) throws AppExceptions{
		TaskEntity oldTask=getTaskById(id);
		TaskEntity t=getTaskById(id);
		if (title != null)t.setTitle(title);
		if (description != null) t.setDescription(description);
		if (completed != null) t.setCompleted(completed);
		taskrepository.delete(oldTask);
		addTask(t);
		System.out.println("Updated");	
	}
	
	public List<TaskEntity> getAllCompletedTasks(){
		return taskrepository.findAll().stream().filter(t -> !t.isCompleted()).toList();
	}


	public void deleteTask(int id) throws TaskNotFoundException{
		TaskEntity t=getTaskById(id);
		taskrepository.delete(t);
		System.out.println("Removed");
	}

}
