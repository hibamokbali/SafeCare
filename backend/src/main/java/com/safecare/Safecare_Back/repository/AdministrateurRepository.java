package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
    Optional<Administrateur> findByEmailIgnoreCase(String email);
}
