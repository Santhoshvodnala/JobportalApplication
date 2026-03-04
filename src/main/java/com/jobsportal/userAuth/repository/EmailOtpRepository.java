package com.jobsportal.userAuth.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobsportal.userAuth.entity.EmailOtp;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {
    Optional<EmailOtp> findTopByEmailAndUsedFalseOrderByCreatedAtDesc(String email);

    List<EmailOtp> findByEmailAndCreatedAtAfter(String email, Instant after);

    boolean existsByEmailAndUsedTrue(String email);

}
