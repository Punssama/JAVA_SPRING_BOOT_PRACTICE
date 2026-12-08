package com.java.spring_boot_practice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.java.spring_boot_practice.models.User;
import java.util.List;
import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Long> {
    List<User> findAll();

    Optional<User> findByUserId(Long userId);

    Optional<User> findByUserName(String userName);

    Optional<User> findByEmail(String email);

}
