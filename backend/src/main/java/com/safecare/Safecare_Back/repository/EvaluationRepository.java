package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    boolean existsByReservationId(Long reservationId);

    Optional<Evaluation> findByReservationId(Long reservationId);

    List<Evaluation> findByReservationPrestataireIdOrderByDateEvaluationDesc(Long prestataireId);

    // null si aucune évaluation
    @Query("select avg(e.note) from Evaluation e where e.reservation.prestataire.id = :prestataireId")
    Double moyenneParPrestataire(@Param("prestataireId") Long prestataireId);

    @Query("select avg(e.note) from Evaluation e")
    Double moyenneGlobale();
}
