package com.example.tasktracker_service.serviceblock;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.context.SecurityContextHolder;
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
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		User existingUser=userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException("User doesn't Exist") );

		TaskEntity taskEntity =taskrepository.findByTitleAndUserUserId(task.getTitle(),userId);
		boolean existes=false;
		if (taskEntity != null) {
			existes=taskEntity.getTitle().equalsIgnoreCase(task.getTitle());
		}
		if(existes) {
			throw new DuplicateTaskExceptions("Task id : "+task.getId() +" already exists with that title");
		}
		task.setUser(existingUser);
		System.out.println("Added");
		return taskrepository.save(task);
	}
	
	public List<TaskEntity> getAllTasks(){
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		return taskrepository.findAllByUserUserId(userId);
	}
	
	public void getPendingTasks() {
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		taskrepository.findAllByUserUserId(userId).stream().filter(t -> !t.isCompleted()).forEach(System.out::println);
	}
	
	public TaskEntity getTaskById(int taskId) throws TaskNotFoundException{
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		TaskEntity task=taskrepository.findByIdAndUserUserId(taskId,userId);
		if(task!=null)
			return task;
		else
			throw new TaskNotFoundException("Task Not found with id: "+taskId);
	}
	
	public TaskEntity updateTask(int taskId,TaskEntity task) throws AppExceptions{
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		TaskEntity oldTask=taskrepository.findByIdAndUserUserId(taskId,userId);
		if(oldTask==null) {
			throw new TaskNotFoundException("Task Not found with id: "+taskId);
		}
		if (task.getTitle() != null) {
	        if (!task.getTitle().equals(oldTask.getTitle())) {

	            TaskEntity existingTask = taskrepository.findByTitleAndUserUserId(task.getTitle(), userId);

	            // FIX: ignore the same task during duplicate check
	            if (existingTask != null && existingTask.getId() != oldTask.getId()) {
	                throw new AppExceptions("Task with title '" + task.getTitle() + "' already exists");
	            }

	            oldTask.setTitle(task.getTitle());
	        }
	    }

		if (task.getDescription() != null) oldTask.setDescription(task.getDescription());
		if (task.isCompleted() != null) oldTask.setCompleted(task.isCompleted());
		if (task.getEndTime() != null) {
			if(task.getEndDate()!=null) {
				oldTask.setEndTime(task.getEndTime());
				oldTask.setEndDate(task.getEndDate());
			}
			else {
				throw new AppExceptions("End Date is required when End Time is provided");
			}
		}
		if (task.getEndDate()!=null) oldTask.setEndDate(task.getEndDate());
		return taskrepository.save(oldTask);
	}
	
	public List<TaskEntity> getAllCompletedTasks(){
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		return taskrepository.findAllByUserUserId(userId).stream().filter(t -> !t.isCompleted()).toList();
	}


	public void deleteTask(int id) throws TaskNotFoundException{
		TaskEntity t=getTaskById(id);
		taskrepository.delete(t);
		System.out.println("Removed");
	}

}
