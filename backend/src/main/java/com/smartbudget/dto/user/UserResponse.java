package com.smartbudget.dto.user;

public record UserResponse(
        Long id,
        String username,
        String email
) {
}
