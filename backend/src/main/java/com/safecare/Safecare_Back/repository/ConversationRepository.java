package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByClientIdAndPrestataireId(Long clientId, Long prestataireId);

    List<Conversation> findByPrestataireId(Long prestataireId);

    List<Conversation> findByClientId(Long clientId);

    boolean existsByPrestataireId(Long prestataireId);
}
