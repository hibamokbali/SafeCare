package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Document;
import com.safecare.Safecare_Back.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService service;

    @GetMapping("/prestataires/{prestataireId}/documents")
    public List<Document> lister(@PathVariable Long prestataireId) {
        return service.listerParPrestataire(prestataireId);
    }

    @GetMapping("/documents/{id}")
    public Document trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping("/prestataires/{prestataireId}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public Document ajouter(@PathVariable Long prestataireId, @Valid @RequestBody Document document) {
        return service.ajouter(prestataireId, document);
    }

    @PutMapping("/documents/{id}")
    public Document modifier(@PathVariable Long id, @Valid @RequestBody Document document) {
        return service.modifier(id, document);
    }

    @DeleteMapping("/documents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
