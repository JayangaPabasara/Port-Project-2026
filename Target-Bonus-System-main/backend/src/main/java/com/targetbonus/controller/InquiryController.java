package com.targetbonus.controller;

import com.targetbonus.model.Inquiry;
import com.targetbonus.model.User;
import com.targetbonus.payload.request.InquiryRequest;
import com.targetbonus.payload.request.ResolveInquiryRequest;
import com.targetbonus.repository.UserRepository;
import com.targetbonus.service.InquiryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    @Autowired
    private InquiryService inquiryService;

    @Autowired
    private UserRepository userRepository;

    private String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @PostMapping
    @PreAuthorize("hasRole('DATA_ENTRY')")
    public ResponseEntity<Inquiry> create(@Valid @RequestBody InquiryRequest request) {
        String username = currentUsername();
        User user = userRepository.findByUsername(username).orElse(null);
        String fullName = user != null ? user.getFullName() : null;
        String userId = user != null ? user.getUserId() : null;
        Inquiry created = inquiryService.create(request.getTitle(), request.getMessage(), username, fullName, userId);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
    public ResponseEntity<List<Inquiry>> getAll() {
        return ResponseEntity.ok(inquiryService.getAll());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('DATA_ENTRY')")
    public ResponseEntity<List<Inquiry>> getByCurrentUser() {
        return ResponseEntity.ok(inquiryService.getByUser(currentUsername()));
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
    public ResponseEntity<?> resolve(@PathVariable Long id, @RequestBody ResolveInquiryRequest request) {
        try {
            Inquiry resolved = inquiryService.resolve(id, request.getResolverNote(), currentUsername());
            return ResponseEntity.ok(resolved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DATA_ENTRY')")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody InquiryRequest request) {
        try {
            Inquiry updated = inquiryService.update(id, request.getTitle(), request.getMessage(), currentUsername());
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DATA_ENTRY')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            inquiryService.delete(id, currentUsername());
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
