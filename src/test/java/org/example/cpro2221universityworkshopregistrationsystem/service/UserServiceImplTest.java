package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.UserResponse;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ResourceNotFoundException;
import org.example.cpro2221universityworkshopregistrationsystem.mapper.UserMapper;
import org.example.cpro2221universityworkshopregistrationsystem.model.User;
import org.example.cpro2221universityworkshopregistrationsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;
    @Mock
    UserMapper userMapper;
    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserServiceImpl userService;

    @Test
    void createUser_throwsWhenEmailExists() {
        CreateUserRequest req = new CreateUserRequest("A", "a@b.com", "password12", "ATTENDEE");
        when(userRepository.existsByEmailIgnoreCase("a@b.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Email already exists");
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_encodesPasswordAndSetsAttendeeRole() {
        CreateUserRequest req = new CreateUserRequest("A", "new@b.com", "password12", "ADMIN");
        User entity = new User();
        User saved = new User();
        saved.setId(1L);
        when(userRepository.existsByEmailIgnoreCase("new@b.com")).thenReturn(false);
        when(userMapper.createEntity(req)).thenReturn(entity);
        when(passwordEncoder.encode("password12")).thenReturn("ENC_HASH");
        when(userRepository.save(entity)).thenReturn(saved);
        when(userMapper.toResponse(saved)).thenReturn(new UserResponse());

        userService.createUser(req);

        verify(passwordEncoder).encode("password12");
        assertThat(entity.getPassword_hash()).isEqualTo("ENC_HASH");
        assertThat(entity.getRole()).isEqualTo("ATTENDEE");
        verify(userRepository).save(entity);
    }

    @Test
    void getUserById_throwsWhenMissing() {
        when(userRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with id");
    }

    @Test
    void getUserIdByEmail_throwsWhenMissing() {
        when(userRepository.findByEmailIgnoreCase("x@y.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserIdByEmail("x@y.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with email");
    }

    @Test
    void updateUser_throwsWhenMissing() {
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(7L, new UpdateUserRequest("N", "e@e.com", "pwd12345")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateUser_blankPassword_doesNotReEncode() {
        User existing = new User();
        existing.setId(8L);
        existing.setPassword_hash("OLD_HASH");
        UpdateUserRequest req = new UpdateUserRequest("N", "e@e.com", "");
        when(userRepository.findById(8L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);
        when(userMapper.toResponse(existing)).thenReturn(new UserResponse());

        userService.updateUser(8L, req);

        verify(passwordEncoder, never()).encode(any());
        assertThat(existing.getPassword_hash()).isEqualTo("OLD_HASH");
    }

    @Test
    void updateUser_newPassword_reEncodes() {
        User existing = new User();
        existing.setId(9L);
        existing.setPassword_hash("OLD_HASH");
        UpdateUserRequest req = new UpdateUserRequest("N", "e@e.com", "newpass12");
        when(userRepository.findById(9L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newpass12")).thenReturn("NEW_ENC");
        when(userRepository.save(existing)).thenReturn(existing);
        when(userMapper.toResponse(existing)).thenReturn(new UserResponse());

        userService.updateUser(9L, req);

        verify(passwordEncoder).encode(eq("newpass12"));
        assertThat(existing.getPassword_hash()).isEqualTo("NEW_ENC");
    }

    @Test
    void deleteUser_throwsWhenMissing() {
        when(userRepository.existsById(10L)).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUser(10L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(userRepository, never()).deleteById(any());
    }
}
