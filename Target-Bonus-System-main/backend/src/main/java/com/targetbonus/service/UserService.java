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
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        user.setUsername(username);
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        user.setRole(role);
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
