package com.practica.svc.users.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practica.svc.users.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}