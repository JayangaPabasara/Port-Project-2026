package com.targetbonus.controller;

import com.targetbonus.model.User;
import com.targetbonus.payload.request.CreateDataEntryUserRequest;
import com.targetbonus.payload.response.DataEntryUserResponse;
import com.targetbonus.payload.response.UserResponse;
import com.targetbonus.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/users")
// ← REMOVE the class-level @PreAuthorize
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")        // ← moved here
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        try {
            List<UserResponse> users = userService.getAllUsers().stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            // Catches Hibernate enum mapping errors from old DB rows
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        return ResponseEntity.ok(
            userService.createUser(user.getUsername(), user.getPassword(), user.getRole()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody User user) {
        return ResponseEntity.ok(
            userService.updateUser(id, user.getUsername(), user.getPassword(), user.getRole(), user.getFullName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/next-user-id")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getNextUserId(@RequestParam String payOffice) {
        return ResponseEntity.ok(Map.of("userId", userService.generateNextUserId(payOffice)));
    }

    @PostMapping("/create-data-entry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataEntryUserResponse> createDataEntryUser(
            @Valid @RequestBody CreateDataEntryUserRequest request) {
        User user = userService.createDataEntryUser(
            request.getFullName(), request.getPayOffice(),
            request.getUsername(), request.getPassword());
        return ResponseEntity.ok(DataEntryUserResponse.fromEntity(user, request.getPassword()));
    }
}