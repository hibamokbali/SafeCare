package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Enfant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnfantRepository extends JpaRepository<Enfant, Long> {
    List<Enfant> findByClientId(Long clientId);
}
