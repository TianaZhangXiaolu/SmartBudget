package com.smartbudget.dto.user;

public record LoginResponse( String accessToken,
                             String tokenType,
                             Long userId,
                             String username,
                             String email)
{


}
