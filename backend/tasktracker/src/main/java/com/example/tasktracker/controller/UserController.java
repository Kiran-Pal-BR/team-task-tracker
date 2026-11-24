package com.example.tasktracker.controller;

import com.example.tasktracker.dto.UserCreateRequest;
import com.example.tasktracker.dto.UserPatchRequest;
import com.example.tasktracker.dto.UserResponse;
import com.example.tasktracker.dto.UserUpdateRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.service.UserService;
import com.example.tasktracker.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


 // Post Create a new user

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        UserResponse createdUser = userService.createUser(request, currentUserId);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

  //Get Retrieve all users with pagination, filtering, and sorting

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            Pageable pageable) {
        Page<UserResponse> users = userService.getAllUsers(username, email, pageable);
        return ResponseEntity.ok(users);
    }


   //Get Retrieve a single user by UUID

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }


    //Put Full replacement of an existing user

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> replaceUser(@PathVariable UUID id,
                                            @Valid @RequestBody UserUpdateRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        UserResponse replacedUser = userService.replaceUser(id, request, currentUserId);
        return ResponseEntity.ok(replacedUser);
    }


    //Patch Partial update of an existing user

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> patchUser(@PathVariable UUID id,
                                          @RequestBody UserPatchRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        UserResponse patchedUser = userService.patchUser(id, request, currentUserId);
        return ResponseEntity.ok(patchedUser);
    }


   // Delete a user by UUID

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}