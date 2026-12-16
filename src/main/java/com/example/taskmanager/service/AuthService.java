package com.example.taskmanager.service;

import com.example.taskmanager.dto.request.RegisterRequest;
import com.example.taskmanager.dto.response.RegisterResponse;
import com.example.taskmanager.exception.ResourceConflictException;
import com.example.taskmanager.mapper.AuthMapper;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthMapper authMapper;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthMapper authMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authMapper = authMapper;
    }

    public void validateEmailIsFree(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ResourceConflictException("Email already in use: " + email);
        }
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        validateEmailIsFree(request.getEmail());

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        return authMapper.toRegisterResponse(savedUser);
    }

}
