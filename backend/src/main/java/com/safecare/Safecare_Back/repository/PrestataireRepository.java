package com.safecare.Safecare_Back.repository;


import com.safecare.Safecare_Back.model.Prestataire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestataireRepository extends JpaRepository<Prestataire, Long> {
    List<Prestataire> findAllByOrderByNomAsc();
}
