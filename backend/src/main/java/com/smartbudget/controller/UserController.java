package com.smartbudget.controller;

import com.smartbudget.dto.user.LoginRequest;
import com.smartbudget.dto.user.LoginResponse;
import com.smartbudget.user.User;
import com.smartbudget.user.UserService;
import com.smartbudget.dto.user.RegisterRequest;
import com.smartbudget.dto.user.UserResponse;

import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService userService;

    // Constructor injection
    public UserController(UserService userService){
        this.userService = userService;
    }


    // POST / api/auth/register
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request){
        UserResponse created = userService.registerUser(
                request.getUsername(),
                request.getEmail(),
                request.getPassword());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
            ){
        LoginResponse response = userService.login(
                request.getEmail(),
                request.getPassword()
        );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
