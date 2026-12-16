package com.smartbudget.user;


import com.smartbudget.dto.user.LoginResponse;
import com.smartbudget.dto.user.UserMapper;
import com.smartbudget.dto.user.UserResponse;
import com.smartbudget.exception.DuplicateUserException;
import com.smartbudget.exception.InvalidCredentialsException;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.security.JwtService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse registerUser(
            String username,
            String email,
            String rawPassword
    ) {
        // Normalize user input
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);


        // Check whether user exists
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateUserException("Username already exists:" + normalizedUsername);
        }

        // Check whether email exists
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateUserException("Email already exists:" + normalizedEmail);
        }

        // Encode password

        String encodedPassword = passwordEncoder.encode(rawPassword);

        //  Create user entity
        User user = new User(normalizedUsername, encodedPassword, normalizedEmail);

        // transfer to UserResponse
        User savedUser = userRepository.save(user);
        // Save and return user to Controller

        return UserMapper.toResponse(savedUser);


    }
    @Transactional
    public LoginResponse login(String email, String rawPassword) {

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElse(null);



        if (user == null) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        boolean passwordMatches =
                passwordEncoder.matches(rawPassword, user.getPasswordHash());



        if (!passwordMatches) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return new LoginResponse(
                jwtService.generateToken(user),
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }

}
