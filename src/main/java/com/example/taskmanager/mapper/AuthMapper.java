package com.example.taskmanager.mapper;

import com.example.taskmanager.dto.response.RegisterResponse;
import com.example.taskmanager.model.User;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public RegisterResponse toRegisterResponse(User user) {
        return new RegisterResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

}
