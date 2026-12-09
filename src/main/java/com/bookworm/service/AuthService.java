package com.bookworm.service;

import com.bookworm.dto.UserDto;

public interface AuthService {
    UserDto.AuthResponse register(UserDto.RegistrationRequest request);
    UserDto.AuthResponse login(UserDto.LoginRequest request);
}
