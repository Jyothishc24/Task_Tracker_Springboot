package com.example.tasktracker_service.serviceblock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.tasktracker_service.Entity.Roles;
import com.example.tasktracker_service.Entity.User;
import com.example.tasktracker_service.Jwt.JwtUtil;
import com.example.tasktracker_service.Repo.RolesRepo;
import com.example.tasktracker_service.Repo.UserRepo;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

@Service
@org.springframework.transaction.annotation.Transactional
public class UserServiceImpl {
	
	private final UserRepo userRepository;
	private final NotificationService notificationService;
	private final CacheManager cacheManager;
	private final RolesRepo rolesRepo;
	

	
	public UserServiceImpl(UserRepo userRepo,NotificationService notificationService,CacheManager cacheManager,RolesRepo rolesRepo) {
		this.userRepository=userRepo;
		this.notificationService=notificationService;
		this.cacheManager=cacheManager;
		this.rolesRepo=rolesRepo;
	}
	
	public String registerUser(User user) {
		Roles userRole=rolesRepo.findByName("USER");
		if (userRole == null)
            throw new RuntimeException("Default role USER not found in DB");
		user.setRoles(List.of(userRole));
		User existingEmailUser=userRepository.findByemail(user.getEmail());
		if (user.getEmail()!=null && existingEmailUser!=null && user.getEmail().equals(existingEmailUser.getEmail())) {
			return "Email already exists";	
		}
		User existingPhoneNumberUser=userRepository.findByphonenumber(user.getPhonenumber());
		if (user.getPhonenumber()!=null && existingPhoneNumberUser!=null && user.getPhonenumber().equals(existingPhoneNumberUser.getPhonenumber())) {
			return "phone number already exists";	
		}
		boolean hasContact=(user.getEmail()!=null || user.getPhonenumber()!=null);
		
		if(hasContact) {
			
			if(user.getEmail()!=null) {
				String emailCode=UUID.randomUUID().toString();
				Cache emailCache=cacheManager.getCache("emailPendingUsers");
				emailCache.put(user.getUsername(), new TempUser(user, emailCode));
				notificationService.sendEmail(user.getEmail(), emailCode);
				System.out.println("Email Verification Code sent Successfully - " + emailCode+"  "+user.getUsername());

			}
			if(user.getPhonenumber()!=null) {
				String phoneNumberCode=UUID.randomUUID().toString();
				Cache phoneNumberCache = cacheManager.getCache("phoneNumberPendingUsers");
				phoneNumberCache.put(user.getUsername(), new TempUser(user, phoneNumberCode));
				notificationService.sendSms(user.getPhonenumber(), phoneNumberCode);
				System.out.println("Phone Number Verification Code sent Successfully ");

			}
			
			return "Please Verify";
			
		}
		else {
			user.setEmailVerified(false);
			user.setPhoneNumberVerified(false);
			userRepository.save(user);
			return "User created successfully (not verified yet)";
		}
	}
	
	public String verifyUserEmailWhileRegistring(String username,String verificationCode) {
		Cache emailCache = cacheManager.getCache("emailPendingUsers");
		TempUser tempUser =emailCache.get(username,TempUser.class);
		if(tempUser!=null && tempUser.user.getUsername().equals(username)) {
			if (tempUser.code.equals(verificationCode)) {
				tempUser.user.setEmailVerified(true);
				userRepository.save(tempUser.user);
				emailCache.evict(username);
				return "Email Verification is Successful";
			}
			else {
				return "Incorrect Vrification Code";
			}
		}
		else {
			return "Invalid User Name";
		}
	}
	
	public String verifyUserPhoneNumberWhileRegistring(String username,String verificationCode) {
		Cache phoneNumberCache=cacheManager.getCache("phoneNumberPendingUsers");
		TempUser tempUser= phoneNumberCache.get(username,TempUser.class);
		if(tempUser!=null && tempUser.user.getUsername().equals(username)) {
			if (tempUser.code.equals(verificationCode)) {
				tempUser.user.setPhoneNumberVerified(true);
				userRepository.save(tempUser.user);
				phoneNumberCache.evict(username);
				return "Phone Number Verification is Successful";
			}
			else {
				return "Incorrect Vrification Code";
			}
		}
		else {
			return "Invalid User Name";
		}
	}
	
	public List<User> getAllUsers(){
		return userRepository.findAll();
	}
	
	public Optional<User> getUserById(int userid) {
		return userRepository.findById(userid);
	}
	
	public String loginUser(String username,String password){
		User user = userRepository.findByusername(username);
		
		if (user==null) {
			return "user not found";
		}
		
		if (!user.getPassword().equals(password)) {
			return "Invalid Credentials";
		}
		
		if (!user.isEmailVerified() && !user.isPhoneNumberVerified()) {
			String token = JwtUtil.generateToken(user.getUserId(),user.getRoles());
			return "Bearer is - '" + token + "' [Account not verified. Please verify your email or phone]";
		}
		
		String token = JwtUtil.generateToken(user.getUserId(),user.getRoles());
		return "Bearer is - " + token;
	}
	
	public User getAuthenticatedUser() {
		int userId= (int) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		return userRepository.findById(userId).orElseThrow(()-> new RuntimeException("User not found"));
	}
	
	public String deleteUser() {
		User user = getAuthenticatedUser();
		userRepository.delete(user);
		return "Deleted";
	}
	
	public static class TempUser{
		User user;
		String code;
		
		public TempUser(User user,String code) {
			this.user=user;
			this.code=code;
		}
	}

}
