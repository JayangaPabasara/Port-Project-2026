package com.targetbonus.service;

import com.targetbonus.model.User;
import com.targetbonus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User createUser(String username, String password, User.Role role) {
        // Check if user exists
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            // Update existing user
            User user = existingUser.get();
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            return userRepository.save(user);
        } else {
            // Create new user
            User user = new User(username, passwordEncoder.encode(password), role);
            return userRepository.save(user);
        }
    }

    /**
     * Used by the "Register Personnel" (ADMIN/PAYMENT_OFFICER) signup flow —
     * same as createUser(username, password, role) but also sets fullName and
     * defaults the new account to enabled=true.
     */
    public User createUser(String username, String password, User.Role role, String fullName) {
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            user.setFullName(fullName);
            return userRepository.save(user);
        } else {
            User user = new User(username, passwordEncoder.encode(password), role);
            user.setFullName(fullName);
            user.setEnabled(true);
            return userRepository.save(user);
        }
    }

    /**
     * Enables/disables (denies) a user's access. Guards against an admin
     * denying their own account, and against denying the last remaining
     * enabled ADMIN account (requestingUserId may be null if the caller
     * doesn't need the self-deny check, e.g. system/internal callers).
     */
    public User setEnabled(Long id, boolean enabled, Long requestingUserId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));

        if (!enabled) {
            if (requestingUserId != null && requestingUserId.equals(id)) {
                throw new IllegalArgumentException("You cannot deny your own access.");
            }
            if (user.getRole() == User.Role.ADMIN) {
                long enabledAdmins = userRepository.findAll().stream()
                        .filter(u -> u.getRole() == User.Role.ADMIN && u.isEnabled())
                        .count();
                if (enabledAdmins <= 1) {
                    throw new IllegalArgumentException("Cannot deny access to the last remaining admin.");
                }
            }
        }

        user.setEnabled(enabled);
        return userRepository.save(user);
    }
    
    public User updateUserPassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public User updateUser(Long id, String username, String password, User.Role role) {
        return updateUser(id, username, password, role, null);
    }

    public User updateUser(Long id, String username, String password, User.Role role, String fullName) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        user.setUsername(username);
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        user.setRole(role);
        if (fullName != null) {
            user.setFullName(fullName);
        }
        return userRepository.save(user);
    }

    public String generateNextUserId(String payOffice) {
        String prefix = payOffice.toUpperCase();
        long count = userRepository.countByUserIdStartingWith(prefix);
        int next = (int) (count + 1);
        String candidate = prefix + String.format("%03d", next);
        while (userRepository.existsByUserId(candidate)) {
            next++;
            candidate = prefix + String.format("%03d", next);
        }
        return candidate;
    }

    public User createDataEntryUser(String fullName, String payOffice, String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        String userId = generateNextUserId(payOffice);
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.DATA_ENTRY);
        user.setFullName(fullName);
        user.setPayOffice(payOffice.toUpperCase());
        user.setUserId(userId);
        user.setCreatedAt(java.time.LocalDateTime.now());
        return userRepository.save(user);
    }
}
