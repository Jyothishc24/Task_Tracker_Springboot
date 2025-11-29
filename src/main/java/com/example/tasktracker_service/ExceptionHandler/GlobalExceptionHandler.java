package com.example.tasktracker_service.ExceptionHandler;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.AppExceptions.DuplicateTaskExceptions;
import com.example.AppExceptions.TaskNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	public static class UserNotFoundException extends RuntimeException {
		public UserNotFoundException(String message) {
			super(message);
		}
	}
	
	@ExceptionHandler({DuplicateTaskExceptions.class,TaskNotFoundException.class,UserNotFoundException.class})
	public String handleCheckedExceptions(Exception e) {
		return e.getMessage();
	}
	
	
	@ExceptionHandler(RuntimeException.class)
	public String handleUncheckedExceptions(Exception e) {
		return "Runtime Error: "+e.getMessage();
	}
	
	@ExceptionHandler(Exception.class)
	public String handleAllExceptions(Exception e) {
		return e.getMessage();
	}

}
