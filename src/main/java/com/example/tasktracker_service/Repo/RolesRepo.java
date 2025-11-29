package com.example.tasktracker_service.Repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tasktracker_service.Entity.Roles;

public interface RolesRepo extends JpaRepository<Roles, Integer> {
	Roles findById(int role_id);
	Roles findByName(String name);

	

}
