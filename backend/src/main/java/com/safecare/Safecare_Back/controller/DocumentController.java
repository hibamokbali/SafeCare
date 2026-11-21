package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Document;
import com.safecare.Safecare_Back.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
@RestController
@RequestMapping("/api")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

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
    @PostMapping(value = "/prestataires/{prestataireId}/documents/televerser",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Document televerser(@PathVariable Long prestataireId,
                               @RequestParam("fichier") MultipartFile fichier) {
        return service.televerser(prestataireId, fichier);
    }

    @GetMapping("/documents/{id}/telecharger")
    public ResponseEntity<Resource> telecharger(@PathVariable Long id) {
        Document document = service.trouverParId(id);
        Resource resource = service.telecharger(id);
        String type = URLConnection.guessContentTypeFromName(document.getNomFichier());
        return ResponseEntity.ok()
                .contentType(type == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(type))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(document.getNomFichier(), StandardCharsets.UTF_8).build().toString())
                .body(resource);
    }
    @DeleteMapping("/documents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
