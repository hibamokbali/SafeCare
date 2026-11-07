package com.safecare.Safecare_Back.repository;


import com.safecare.Safecare_Back.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByDestinataireIdOrderByDateEnvoiDesc(Long destinataireId);
}
