package com.targetbonus.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.targetbonus.model.User;
import com.targetbonus.payload.request.LoginRequest;
import com.targetbonus.payload.request.SignupRequest;
import com.targetbonus.payload.response.JwtResponse;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.security.jwt.JwtUtils;
import com.targetbonus.security.services.UserDetailsImpl;
import com.targetbonus.service.UserService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserService userService;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            return ResponseEntity.ok(new JwtResponse(jwt,
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getFullName(),
                    roles));
        } catch (org.springframework.security.authentication.DisabledException e) {
            // Distinct from bad-credentials so the frontend can message it
            // clearly instead of treating it as a normal session-expiry logout.
            return ResponseEntity.status(403)
                    .body(new MessageResponse("Your account is inactive. Contact the administrator."));
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            return ResponseEntity.status(401)
                    .body(new MessageResponse("Error: Invalid username or password!"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new MessageResponse("Error: Authentication failed - " + e.getMessage()));
        }
    }

    @PostMapping("/signup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userService.findByUsername(signUpRequest.getUsername()).isPresent()) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Username is already taken!"));
        }

        String role = signUpRequest.getRole();
        if (role == null || (!role.equals("ADMIN") && !role.equals("PAYMENT_OFFICER"))) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Only ADMIN or PAYMENT_OFFICER can be registered here."));
        }

        // Create new user's account — createUser encodes the password itself,
        // so pass it raw here (do not pre-encode).
        User user = userService.createUser(signUpRequest.getUsername(),
                signUpRequest.getPassword(),
                User.Role.valueOf(role),
                signUpRequest.getFullName());

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
