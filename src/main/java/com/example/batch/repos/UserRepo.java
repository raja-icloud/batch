package com.example.batch.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.batch.entity.User;

public interface UserRepo extends JpaRepository<User, Long> {
    User findByEmail(String email);
}
