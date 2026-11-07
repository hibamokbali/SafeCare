package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Disponibilite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface DisponibiliteRepository extends JpaRepository<Disponibilite, Long> {
    List<Disponibilite> findByPrestataireId(Long prestataireId);
    List<Disponibilite> findByPrestataireIdAndJour(Long prestataireId, DayOfWeek jour);
}
