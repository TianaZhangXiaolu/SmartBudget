
package com.smartbudget.service;

import com.smartbudget.dto.user.UserResponse;
import com.smartbudget.exception.DuplicateUserException;
import com.smartbudget.user.User;
import com.smartbudget.user.UserService;
import com.smartbudget.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldRegisterUserSuccessfully() {
        UserResponse response = userService.registerUser(
                "testuser",
                "testuser@example.com",
                "123456"
        );

        assertNotNull(response.id());
        assertEquals("testuser", response.username());
        assertEquals("testuser@example.com", response.email());

        User savedUser = userRepository.findByEmail("testuser@example.com")
                .orElseThrow();

        assertNotEquals("123456", savedUser.getPasswordHash());
        assertTrue(passwordEncoder.matches(
                "123456",
                savedUser.getPasswordHash()
        ));
    }
    @Test
    void shouldRejectDuplicateEmail(){
        userService.registerUser(
                "user1",
                "user1@example.com",
                "123465"
        );
        assertThrows(
                DuplicateUserException.class,
                () ->{
                    userService.registerUser(
                            "user2",
                            "user1@example.com",
                            "123465"
                    );

                }
        );
    }
    @Test
    void shouldRejectDuplicateUsername(){
        userService.registerUser(
                "user2",
                "user2@example.com",
                "123465"
        );
        assertThrows(
                DuplicateUserException.class,
                () ->{
                    userService.registerUser(
                            "user2",
                            "user3@example.com",
                            "123465"
                    );

                }
        );

    }

}
