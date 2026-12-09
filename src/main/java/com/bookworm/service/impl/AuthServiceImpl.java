package com.bookworm.service.impl;

import com.bookworm.dto.UserDto;
import com.bookworm.entity.Cart;
import com.bookworm.entity.User;
import com.bookworm.entity.UserRole;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.DuplicateResourceException;
import com.bookworm.exception.UnauthorizedException;
import com.bookworm.repository.CartRepository;
import com.bookworm.repository.UserRepository;
import com.bookworm.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    @Override
    @Transactional
    public UserDto.AuthResponse register(UserDto.RegistrationRequest request) {
        log.info("Registering a user: {}", request.getName());
        if (userRepository.existsByEmail(request.getEmail().toLowerCase().trim())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(request.getEmail().toLowerCase().trim())
                .password(request.getPassword()) // In production, hash with BCryptPasswordEncoder
                .role(UserRole.CUSTOMER)
                .build();

        User savedUser = userRepository.save(user);

        // Initialize empty shopping cart for new user
        Cart cart = Cart.builder()
                .user(savedUser)
                .build();
        cartRepository.save(cart);

        log.info("Registered new user with id: {}", savedUser.getId());
        return generateAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto.AuthResponse login(UserDto.LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // Verify password
        if (!user.getPassword().equals(request.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        log.info("User logged in successfully with id: {}", user.getId());
        return generateAuthResponse(user);
    }

    private UserDto.AuthResponse generateAuthResponse(User user) {
        String token = "jwt." + UUID.randomUUID().toString().replace("-", "") + "." + user.getId();
        return UserDto.AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(86400L)
                .user(mapToUserResponse(user))
                .build();
    }

    public static UserDto.Response mapToUserResponse(User user) {
        return UserDto.Response.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole() != null ? user.getRole() : UserRole.CUSTOMER)
                .createdDate(user.getCreatedDate())
                .build();
    }
}
