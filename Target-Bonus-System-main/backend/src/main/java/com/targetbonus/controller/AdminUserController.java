package com.targetbonus.controller;

import com.targetbonus.model.User;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.payload.response.UserResponse;
import com.targetbonus.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin-only user access control (deny/grant) — separate from UserController
 * (/api/users) since it needs a distinct /api/admin/users/** path prefix for
 * WebSecurityConfig matching.
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @PutMapping("/{id}/access")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> setAccess(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        Boolean enabled = body.get("enabled");
        if (enabled == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("enabled is required."));
        }
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            Long requestingUserId = userService.findByUsername(currentUsername)
                    .map(User::getId)
                    .orElse(null);
            User updated = userService.setEnabled(id, enabled, requestingUserId);
            return ResponseEntity.ok(UserResponse.fromEntity(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
