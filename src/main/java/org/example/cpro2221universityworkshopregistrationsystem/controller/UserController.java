package org.example.cpro2221universityworkshopregistrationsystem.controller;
import jakarta.validation.Valid;
import org.example.cpro2221universityworkshopregistrationsystem.api.ApiResponse;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.UserResponse;
import org.example.cpro2221universityworkshopregistrationsystem.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<UserResponse>> getAllUsers() {
        return new ApiResponse<>(true, "Success", userService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserResponse> getUser(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        Long currentId = userService.getUserIdByEmail(authentication.getName());
        if (!isAdmin && !id.equals(currentId)) {
            throw new AccessDeniedException("You can only view your own user profile.");
        }
        return new ApiResponse<>(true, "Success", userService.getUserById(id));
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> createUser(@RequestBody @Valid CreateUserRequest request) {
        return new ApiResponse<>(true, "Success", userService.createUser(request));
    }

    @PatchMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserResponse> updateUser(@PathVariable Long id, @RequestBody @Valid UpdateUserRequest request) {
        return new ApiResponse<>(true, "Success", userService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return new ApiResponse<>(true, "Success", null);
    }
}
