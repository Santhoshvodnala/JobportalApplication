package com.jobsportal.userAuth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobsportal.userAuth.entity.User;

public interface UserRespository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String emailString);

    boolean existsByEmail(String email);
}
