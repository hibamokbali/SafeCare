package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByPrestataireIdOrderByDateDebutDesc(Long prestataireId);

    List<Reservation> findByClientEmailIgnoreCaseOrderByDateDebutDesc(String email);

    boolean existsByPrestataireId(Long prestataireId);
}
