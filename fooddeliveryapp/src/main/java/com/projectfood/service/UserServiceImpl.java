package com.projectfood.service;

import com.projectfood.entity.User;
import com.projectfood.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User u) {
        if (repo.existsByName(u.getName())) {
            throw new IllegalArgumentException("User already exists with this username");
        }
        if (repo.existsByEmail(u.getEmail())) {
            throw new IllegalArgumentException("User already exists with this email");
        }

        // Hash password before saving
        u.setPassword(passwordEncoder.encode(u.getPassword()));
        return repo.save(u);
    }

    @Override
    public User login(String name, String rawPassword) {
        User user = repo.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Check raw password against hashed password
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return user;
    }

    @Override
    public User findByUsername(String name) {
        return repo.findByName(name).orElse(null);
    }
}
