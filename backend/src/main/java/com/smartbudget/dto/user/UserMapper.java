package com.smartbudget.dto.user;

import com.smartbudget.user.User;

public class UserMapper {
    public static UserResponse toResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
