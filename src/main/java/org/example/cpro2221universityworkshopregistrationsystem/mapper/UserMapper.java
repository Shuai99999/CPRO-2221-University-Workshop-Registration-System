package org.example.cpro2221universityworkshopregistrationsystem.mapper;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.UserResponse;
import org.example.cpro2221universityworkshopregistrationsystem.model.User;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateUserRequest;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User createEntity(CreateUserRequest request) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword_hash(request.getPassword());
        user.setRole(request.getRole());
        return user;
    }

    public void updateEntity(User user, UpdateUserRequest request) {
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword_hash(request.getPassword());
        }
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPassword_hash(), user.getRole());
    }
}
