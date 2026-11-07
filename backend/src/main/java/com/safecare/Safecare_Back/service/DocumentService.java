package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Document;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.repository.DocumentRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final PrestataireRepository prestataireRepository;

    @Transactional(readOnly = true)
    public List<Document> listerParPrestataire(Long prestataireId) {
        verifierPrestataire(prestataireId);
        return documentRepository.findByPrestataireId(prestataireId);
    }

    @Transactional(readOnly = true)
    public Document trouverParId(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable : " + id));
    }

    @Transactional
    public Document ajouter(Long prestataireId, Document document) {
        Prestataire prestataire = verifierPrestataire(prestataireId);
        document.setId(null);
        document.setPrestataire(prestataire);
        return documentRepository.save(document);
    }

    @Transactional
    public Document modifier(Long id, Document donnees) {
        Document document = trouverParId(id);
        document.setNomFichier(donnees.getNomFichier());
        document.setChemin(donnees.getChemin());
        return documentRepository.save(document);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!documentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable : " + id);
        }
        documentRepository.deleteById(id);
    }

    private Prestataire verifierPrestataire(Long id) {
        return prestataireRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + id));
    }
}
