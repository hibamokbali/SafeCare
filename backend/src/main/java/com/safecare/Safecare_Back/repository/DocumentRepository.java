package com.safecare.Safecare_Back.repository;

import com.safecare.Safecare_Back.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByPrestataireId(Long prestataireId);
}
