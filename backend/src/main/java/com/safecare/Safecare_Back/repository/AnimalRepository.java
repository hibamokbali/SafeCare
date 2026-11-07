package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
    List<Animal> findByClientId(Long clientId);
}
