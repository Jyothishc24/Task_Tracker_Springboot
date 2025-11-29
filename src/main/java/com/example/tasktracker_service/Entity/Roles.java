package com.example.tasktracker_service.Entity;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="roles")
public class Roles implements GrantedAuthority{
	
	@Id
	private int role_id;
	
	@Column(nullable = false,unique = true)
	private String name;
	
	public Roles() {}
	
	public Roles(int role_id, String name) {
		
		this.role_id = role_id;
		this.name = name;
	}



	public int getRole_id() {
		return role_id;
	}

	public void setRole_id(int role_id) {
		this.role_id = role_id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	@Override
	public String getAuthority() {
	    return "ROLE_" + this.name;   // Example: USER -> ROLE_USER
	}


	@Override
	public String toString() {
		return "Roles [role_id=" + role_id + ", name=" + name + "]";
	}

		

}
