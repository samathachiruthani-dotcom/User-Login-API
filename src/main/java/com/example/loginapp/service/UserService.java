package com.example.loginapp.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.loginapp.dto.LoginRequest;
import com.example.loginapp.dto.RegisterRequest;
import com.example.loginapp.entity.User;
import com.example.loginapp.repository.UserRepository;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String register(RegisterRequest request) {
        // 1. Check if username already exists
        if (userRepository.existsByUsername(request.username())) {
            return "USERNAME_TAKEN";
        }

        // 2. Create new User entity
        User user = new User();
        user.setUsername(request.username());
       // user.setPassword(request.password()); // later we can encode
        String hashed = passwordEncoder.encode(request.password());
        user.setPassword(hashed);
        user.setEmail(request.email());

        // 3. Save to DB
        userRepository.save(user);

        return "REGISTERED";
    }

    public boolean validateLogin(LoginRequest request) {
        Optional<User> optionalUser = userRepository.findByUsername(request.username());

        if (optionalUser.isEmpty()) {
            return false; // username not found
        }

        User user = optionalUser.get();
        // For now, plain text comparison
        //return user.getPassword().equals(request.password());
        return passwordEncoder.matches(request.password(), user.getPassword());
    }
    public List<User> getAllUsers() {
    return userRepository.findAll();
}
}
