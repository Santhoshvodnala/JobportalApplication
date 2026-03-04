package com.jobsportal.userAuth.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.jobsportal.userAuth.dto.LoginRequest;
import com.jobsportal.userAuth.dto.RegisterRequest;
import com.jobsportal.userAuth.dto.TokenResponse;
import com.jobsportal.userAuth.dto.UserResponse;
import com.jobsportal.userAuth.dto.UserupdatedDto;
import com.jobsportal.userAuth.exception.UserAlreadyExistsException;
import com.jobsportal.userAuth.exception.UserNotFoundException;
import com.jobsportal.userAuth.service.AuthService;
import com.jobsportal.userAuth.service.JwtService;
import com.jobsportal.userAuth.service.OtpService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private JwtService jwtService;

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        Boolean existmail = authService.emailExists(email);
        if (existmail) {
            return ResponseEntity.status(409).body("email already exists");
        }
        return ResponseEntity.ok(otpService.requestOtp(email));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String otp = req.get("otp");

        boolean verified = otpService.verifyOtp(email, otp);

        if (!verified) {
            return ResponseEntity.status(400).body("Invalid or expired OTP");
        }

        return ResponseEntity.ok("OTP verified successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest registerRequest) throws UserAlreadyExistsException {

        if (authService.emailExists(registerRequest.email())) {
            throw new UserAlreadyExistsException("User with email already exists");
        }

        if (!otpService.isEmailVerified(registerRequest.email())) {
            return ResponseEntity.status(400).body(null);
        }

        return ResponseEntity.ok(authService.register(registerRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest loginRequest)
            throws UserAlreadyExistsException {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication,
            @RequestHeader(name = "Authorization", required = false) String authHeader) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }
            String principal = (String) authentication.getPrincipal();
            return ResponseEntity.ok(authService.getUserByEmail(principal));
        } catch (Exception e) {
            e.printStackTrace(); // copy-paste this stacktrace here
            return ResponseEntity.status(500).body(Map.of("message", "Server error"));
        }
    }

    @PutMapping("/updateProfile")
    public ResponseEntity<UserupdatedDto> updateUserProfile(
            Authentication authentication,
            @RequestBody UserupdatedDto userDto) {

        System.out.println("[AuthController] /updateProfile authentication: " + authentication);

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        if (userDto == null) {
            return ResponseEntity.badRequest().build();
        }

        String email = (String) authentication.getPrincipal();

        try {
            UserupdatedDto updatedUser = authService.updateUserUsingEmail(userDto, email);
            return ResponseEntity.ok(updatedUser);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
}
