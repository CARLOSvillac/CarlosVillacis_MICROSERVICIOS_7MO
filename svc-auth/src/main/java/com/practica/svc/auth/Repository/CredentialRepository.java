package com.practica.svc.auth.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practica.svc.auth.model.Credential;

public interface CredentialRepository extends JpaRepository<Credential, Long> {
    
	Optional<Credential> findByUsername(String username);
}