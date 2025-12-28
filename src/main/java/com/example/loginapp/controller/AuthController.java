package com.example.loginapp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
//import jakarta.validation.valid;
import jakarta.validation.Valid;
import com.example.loginapp.dto.LoginRequest;
import com.example.loginapp.dto.LoginResponse;
import com.example.loginapp.dto.RegisterRequest;
import com.example.loginapp.service.UserService;
import java.util.List;
import com.example.loginapp.entity.User;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        String result = userService.register(request);

        if ("REGISTERED".equals(result)) {
            return ResponseEntity.ok(
                new LoginResponse("SUCCESS", "User registered successfully")
            );
        } else if ("USERNAME_TAKEN".equals(result)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new LoginResponse("FAILURE", "Username already exists"));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new LoginResponse("FAILURE", "Unknown error"));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        boolean valid = userService.validateLogin(request);

        if (valid) {
            return ResponseEntity.ok(
                new LoginResponse("SUCCESS", "Login successful")
            );
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new LoginResponse("FAILURE", "Invalid username or password"));
        }
    }
    @GetMapping("/debug/users-raw")
public List<User> rawUsers() {
    return userService.getAllUsers();
}

}
