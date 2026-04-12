package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.UserResponse;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ResourceNotFoundException;
import org.example.cpro2221universityworkshopregistrationsystem.model.User;
import org.example.cpro2221universityworkshopregistrationsystem.repository.UserRepository;
import org.example.cpro2221universityworkshopregistrationsystem.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {
        return userRepository.findById(id).map(userMapper::toResponse).orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    @Override
    public Long getUserIdByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(User::getId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        User user = userMapper.createEntity(request);
        user.setPassword_hash(passwordEncoder.encode(request.getPassword()));
        user.setRole("ATTENDEE");
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        return userRepository.findById(id).map(user -> {
            userMapper.updateEntity(user, request);
            if(request.getPassword() != null && !request.getPassword().isBlank()) {
                user.setPassword_hash(passwordEncoder.encode(request.getPassword()));
            }
            User updatedUser = userRepository.save(user);
            return userMapper.toResponse(updatedUser);
        }).orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new ResourceNotFoundException("User not found with id " + id);
        }
    }
}