package com.bookworm.service;

import com.bookworm.dto.UserDto;

public interface UserService {
    UserDto.Response getCurrentUser(Long userId);
    UserDto.Response updateCurrentUser(Long userId, UserDto.UpdateRequest request);
    UserDto.ListResponse getAllUsers(int page, int limit);
    UserDto.Response getUserById(Long id);
    void deleteUserById(Long id);
}
