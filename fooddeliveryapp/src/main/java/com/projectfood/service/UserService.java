package com.projectfood.service;



import com.projectfood.entity.User;

public interface UserService {
    User register(User u);
    User login(String name, String rawPassword);
	User findByUsername(String name);
	
}
