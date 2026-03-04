package com.jobsportal.userAuth.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jobsportal.userAuth.dto.LoginRequest;
import com.jobsportal.userAuth.dto.RegisterRequest;
import com.jobsportal.userAuth.dto.TokenResponse;
import com.jobsportal.userAuth.dto.UserResponse;
import com.jobsportal.userAuth.dto.UserupdatedDto;
import com.jobsportal.userAuth.entity.EmailOtp;
import com.jobsportal.userAuth.entity.User;
import com.jobsportal.userAuth.exception.UserAlreadyExistsException;
import com.jobsportal.userAuth.exception.UserNotFoundException;
import com.jobsportal.userAuth.repository.EmailOtpRepository;
import com.jobsportal.userAuth.repository.UserRespository;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRespository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final EmailOtpRepository emailOtpRepository;

    public String sendOtp(String email) throws UserAlreadyExistsException {
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);

        EmailOtp otpEntity = emailOtpRepository
                .findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email)
                .orElse(new EmailOtp());

        otpEntity.setEmail(email);
        otpEntity.setCode(otp);
        otpEntity.setUsed(false);
        otpEntity.setCreatedAt(Instant.now());
        otpEntity.setExpiresAt(Instant.now().plusSeconds(5 * 60));

        emailOtpRepository.save(otpEntity);

        emailService.sendemailOtp(email, otp);

        return "OTP sent to email!";
    }

    public UserResponse register(RegisterRequest registerRequest) throws UserAlreadyExistsException {
        if (userRepository.existsByEmail(registerRequest.email())) {
            throw new UserAlreadyExistsException("Email already Exists");
        }

        User user = new User();
        user.setEmail(registerRequest.email());
        user.setPassword(passwordEncoder.encode(registerRequest.password()));
        user.setRole(registerRequest.role());
        user.setAddress(registerRequest.address());
        user.setCountryCode(registerRequest.countryCode());
        user.setPhone(registerRequest.phone());
        user.setFullName(registerRequest.fullName());

        User saved = userRepository.save(user);

        // IMPORTANT: order must match the UserResponse record definition
        return new UserResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getRole(),
                saved.getFullName(),
                saved.getCountryCode(),
                saved.getPhone(),
                saved.getAddress());
    }

    public TokenResponse login(LoginRequest loginRequest) throws UserAlreadyExistsException {
        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new UserAlreadyExistsException("Invalid Email or credentials"));

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid Email or credentials");
        }
        String token = jwtService.generateToken(user);

        return new TokenResponse(token);
    }

    // helper to retrieve user by email (throws if not found)
    public UserResponse getUserByEmail(String email) throws UserNotFoundException {
        return userRepository.findByEmail(email)
                .map(u -> new UserResponse(
                        u.getId(),
                        u.getEmail(),
                        u.getRole(),
                        u.getFullName(),
                        u.getCountryCode(),
                        u.getPhone(),
                        u.getAddress()))
                .orElseThrow(() -> new UserNotFoundException("User not found for email: " + email));
    }

    // update by email
    public UserupdatedDto updateUserUsingEmail(UserupdatedDto dto, String email) throws UserNotFoundException {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email required");
        }

        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found"));

        if (dto.fullName() != null && !dto.fullName().isBlank())
            user.setFullName(dto.fullName());
        if (dto.phone() != null)
            user.setPhone(dto.phone());
        if (dto.address() != null)
            user.setAddress(dto.address());

        User updated = userRepository.save(user);

        return new UserupdatedDto(updated.getFullName(), updated.getPhone(), updated.getAddress());
    }

    // backwards-compatible: update by token (validates token inside)
    public UserupdatedDto updateUserUsingToken(UserupdatedDto dto, String token)
            throws UserNotFoundException {
        String email = jwtService.extractEmail(token);
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid token");
        }
        return updateUserUsingEmail(dto, email);
    }

    public boolean emailExists(
            String email) {
        Optional<User> emailString = userRepository.findByEmail(email);
        if (emailString.isPresent()) {
            return true;
        }
        return false;
    }
}
