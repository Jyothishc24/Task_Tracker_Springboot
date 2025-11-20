package com.example.tasktracker_service.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.web.jsf.FacesContextUtils;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.*;

@Entity
@Table(name = "tasks")
public class TaskEntity { // notice we rename it to avoid conflict with JAR Task

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int task_id;

    @Column(nullable = false)
    private String title;

    @Column
    private String description;

    @Column
    private Boolean completed;

    // Optional: link to user
    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    @JsonBackReference
    private User user;
    
    @Column(nullable = false,updatable = false)
    private LocalDateTime Created_Date_Time;
    
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    
    // Constructors, getters, setters, toString
    public TaskEntity() {}
    public TaskEntity(String title, String description, Boolean completed) {
        this.title = title;
        this.description = description;
        this.completed = completed;
    }
    
    @PrePersist
    protected void onCreate() {
    	this.Created_Date_Time = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
    	this.updatedAt=LocalDateTime.now();
    }
    
	public int getId() {
		return task_id;
	}
	public void setId(int id) {
		this.task_id = id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Boolean isCompleted() {
		return completed;
	}
	public void setCompleted(Boolean completed) {
		this.completed = completed;
	}
	public User getUser() {
		return user;
	}
	public void setUser(User user) {
		this.user = user;
	}
	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}
	public LocalTime getEndTime() {
		return endTime;
	}
	public LocalDate getEndDate() {
		return endDate;
	}
	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}
	public LocalDateTime getCreated_Date_Time() {
		return Created_Date_Time;
	}
	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
	@Override
	public String toString() {
		return "TaskEntity [task_id=" + task_id + ", title=" + title + ", description=" + description + ", completed="
				+ completed + ", user=" + user + ", Created_Date_Time=" + Created_Date_Time + ", updatedAt=" + updatedAt
				+ ", endTime=" + endTime + ", endDate=" + endDate + "]";
	}
	
	
}
