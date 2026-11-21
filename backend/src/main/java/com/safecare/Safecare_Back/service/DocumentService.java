package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Document;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.repository.DocumentRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final PrestataireRepository prestataireRepository;

    public DocumentService(DocumentRepository documentRepository, PrestataireRepository prestataireRepository) {
        this.documentRepository = documentRepository;
        this.prestataireRepository = prestataireRepository;
    }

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
    @Value("${safecare.upload-dir:uploads}")
    private String dossierBase;

    @Transactional
    public Document televerser(Long prestataireId, MultipartFile fichier) {
        Prestataire prestataire = verifierPrestataire(prestataireId);
        if (fichier.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le fichier est vide");
        }
        String nomOriginal = Paths.get(
                        fichier.getOriginalFilename() == null ? "document" : fichier.getOriginalFilename())
                .getFileName().toString();
        String nomStocke = UUID.randomUUID() + "-" + nomOriginal;

        try {
            Path dossier = Paths.get(dossierBase).toAbsolutePath().normalize()
                    .resolve(String.valueOf(prestataireId));
            Files.createDirectories(dossier);
            Files.copy(fichier.getInputStream(), dossier.resolve(nomStocke),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Enregistrement du fichier impossible", e);
        }

        Document document = new Document();
        document.setNomFichier(nomOriginal);
        document.setChemin(prestataireId + "/" + nomStocke);
        document.setPrestataire(prestataire);
        return documentRepository.save(document);
    }

    @Transactional(readOnly = true)
    public Resource telecharger(Long id) {
        Document document = trouverParId(id);
        try {
            Path base = Paths.get(dossierBase).toAbsolutePath().normalize();
            Path fichier = base.resolve(document.getChemin()).normalize();
            if (!fichier.startsWith(base)) {   // empêche de sortir du dossier
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chemin interdit");
            }
            Resource resource = new UrlResource(fichier.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Fichier introuvable : " + document.getNomFichier());
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Chemin invalide", e);
        }
    }
    private Prestataire verifierPrestataire(Long id) {
        return prestataireRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + id));
    }
}
