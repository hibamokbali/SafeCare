package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Badge;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.model.StatutCompte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PrestataireRepository extends JpaRepository<Prestataire, Long> {

    List<Prestataire> findAllByOrderByNomAsc();

    Optional<Prestataire> findByEmailIgnoreCase(String email);

    List<Prestataire> findByStatutCompteOrderByNomAsc(StatutCompte statutCompte);

    long countByStatutCompte(StatutCompte statutCompte);

    long countByBadge(Badge badge);
}
