package com.bookworm.service.impl;

import com.bookworm.dto.PaginationMeta;
import com.bookworm.dto.UserDto;
import com.bookworm.entity.User;
import com.bookworm.exception.DuplicateResourceException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.UserRepository;
import com.bookworm.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDto.Response getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return AuthServiceImpl.mapToUserResponse(user);
    }

    @Override
    @Transactional
    public UserDto.Response updateCurrentUser(Long userId, UserDto.UpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName().trim());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().toLowerCase().trim();
            if (!newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new DuplicateResourceException("Email '" + newEmail + "' is already in use by another account");
            }
            user.setEmail(newEmail);
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(request.getPassword());
        }

        User updatedUser = userRepository.save(user);
        log.info("Updated profile for user id: {}", userId);
        return AuthServiceImpl.mapToUserResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto.ListResponse getAllUsers(int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), limit, Sort.by("id").ascending());
        Page<User> userPage = userRepository.findAll(pageable);

        List<UserDto.Response> userDtos = userPage.getContent().stream()
                .map(AuthServiceImpl::mapToUserResponse)
                .toList();

        PaginationMeta pagination = PaginationMeta.builder()
                .currentPage(page)
                .totalPages(userPage.getTotalPages())
                .pageSize(limit)
                .totalItems(userPage.getTotalElements())
                .build();

        return UserDto.ListResponse.builder()
                .users(userDtos)
                .pagination(pagination)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto.Response getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return AuthServiceImpl.mapToUserResponse(user);
    }

    @Override
    @Transactional
    public void deleteUserById(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        log.info("Deleted user with id: {}", id);
    }
}
