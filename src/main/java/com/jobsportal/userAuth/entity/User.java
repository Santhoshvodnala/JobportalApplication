package com.jobsportal.userAuth.entity;

import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 191)
    private String email;

    @Column(nullable = false, length = 255)
    private String password; // BCrypt fits

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private boolean emailVerified = false;

    // ---------- NEW FIELDS ----------
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "country_code", length = 10)
    @Pattern(regexp = "^\\+?[0-9]{1,4}$", message = "Invalid country code")
    private String countryCode;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "address", nullable = true, length = 200)
    private String address;
    // --------------------------------

    private Instant createdAt = Instant.now();

}
