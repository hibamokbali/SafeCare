package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Reservation;
import com.safecare.Safecare_Back.model.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByPrestataireIdOrderByDateDebutDesc(Long prestataireId);

    List<Reservation> findByClientEmailIgnoreCaseOrderByDateDebutDesc(String email);

    List<Reservation> findByClientIdOrderByDateDebutDesc(Long clientId);

    boolean existsByPrestataireId(Long prestataireId);

    // créneau déjà pris ?
    @Query("select count(r) > 0 from Reservation r where r.prestataire.id = :prestataireId "
            + "and r.statut <> com.safecare.Safecare_Back.model.StatutReservation.ANNULEE "
            + "and r.dateDebut < :fin and r.dateFin > :debut")
    boolean existeChevauchement(@Param("prestataireId") Long prestataireId,
                                @Param("debut") LocalDateTime debut,
                                @Param("fin") LocalDateTime fin);

    long countByStatut(StatutReservation statut);

    @Query("select coalesce(sum(r.montant), 0) from Reservation r "
            + "where r.statut = com.safecare.Safecare_Back.model.StatutReservation.CONFIRMEE")
    double montantTotalConfirme();
}
