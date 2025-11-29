package com.example.tasktracker_service.serviceblock;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
	
	private final JavaMailSender mailSender;
	
	public NotificationService(JavaMailSender mailSender) {
		this.mailSender=mailSender;
	}
	
	public void sendEmail(String email,String code) {
		SimpleMailMessage message=new SimpleMailMessage();
		message.setTo(email);
		message.setSubject("Task Tracker Verification Code");
		message.setText("Hello! Your verification code is: " + code);
		mailSender.send(message);
		System.out.println("Email sent to " + email);
	}
	
	public void sendSms(String phonenumber,String code) {
		 System.out.println("📱 [MOCK SMS] Sent Code: " + code);
	     System.out.println("✅ (Note: This is a mock message for testing. No real SMS sent.)");
	}

}
