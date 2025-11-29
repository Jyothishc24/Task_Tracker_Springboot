package com.example.tasktracker_service.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.tasktracker_service.Entity.User;
import com.example.tasktracker_service.serviceblock.UserServiceImpl;

@RestController
@RequestMapping("/users")
public class UserController {
	private final UserServiceImpl userServiceImpl;
	
	public UserController(UserServiceImpl userServiceImpl) {
		this.userServiceImpl=userServiceImpl;
	}
	
	@PostMapping("/register")
	public ResponseEntity<String> registerUser(@RequestBody User user){
		 String result= userServiceImpl.registerUser(user);
		 return ResponseEntity.ok(result);
	}
	
	@PostMapping("/verify/phonewhileregistring")
	public ResponseEntity<String> verifyPhoneWhileRegistring(@RequestParam("username") String username,@RequestParam("verificationCode") String verificationCode){
		String result=userServiceImpl.verifyUserPhoneNumberWhileRegistring(username, verificationCode);
		if (result.contains("Successful")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
		
	}
	
	@PostMapping("/verify/emailwhileregistring")
	public ResponseEntity<String> verifyEmailWhileRegistring(@RequestParam("username") String username,@RequestParam("verificationCode") String verificationCode){
		String result=userServiceImpl.verifyUserEmailWhileRegistring(username, verificationCode);
		if (result.contains("Successful")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
		
	}
	
	@DeleteMapping("/delete")
	public ResponseEntity<String> deleteUser(){
		String result = userServiceImpl.deleteUser();
		return ResponseEntity.ok(result);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userServiceImpl.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable int id) {
        Optional<User> user = userServiceImpl.getUserById(id);
        return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestParam("username") String username,@RequestParam("password") String password){
    	String token = userServiceImpl.loginUser(username, password);
    	return ResponseEntity.ok(token);
    }
}
