package com.example.tasktracker_service.Repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tasktracker_service.Entity.User;

public interface UserRepo extends JpaRepository<User, Integer> {
	User findByusername(String username);
	User findByemail(String email);
	User findByphonenumber(String phonenumber);

}
