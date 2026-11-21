package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Babysitter;
import com.safecare.Safecare_Back.model.Petsitter;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.service.PrestataireService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PrestataireController {

    private final PrestataireService service;

    public PrestataireController(PrestataireService service) {
        this.service = service;
    }

    @GetMapping("/prestataires")
    public List<Prestataire> lister(@RequestParam(required = false) String ville,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) Double tarifMax) {
        return service.rechercher(ville, type, tarifMax);
    }

    @GetMapping("/prestataires/{id}/score")
    public Prestataire score(@PathVariable Long id) {
        return service.consulterScore(id);
    }
    @GetMapping("/prestataires/tous")
    public List<Prestataire> listerTous() {
        return service.listerTous();
    }
    @GetMapping("/prestataires/{id}")
    public Prestataire trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping("/babysitters")
    @ResponseStatus(HttpStatus.CREATED)
    public Babysitter ajouterBabysitter(@Valid @RequestBody Babysitter babysitter) {
        return service.ajouterBabysitter(babysitter);
    }

    @PostMapping("/petsitters")
    @ResponseStatus(HttpStatus.CREATED)
    public Petsitter ajouterPetsitter(@Valid @RequestBody Petsitter petsitter) {
        return service.ajouterPetsitter(petsitter);
    }

    @PutMapping("/babysitters/{id}")
    public Babysitter modifierBabysitter(@PathVariable Long id,
                                         @Valid @RequestBody Babysitter babysitter) {
        return service.modifierBabysitter(id, babysitter);
    }

    @PutMapping("/petsitters/{id}")
    public Petsitter modifierPetsitter(@PathVariable Long id,
                                       @Valid @RequestBody Petsitter petsitter) {
        return service.modifierPetsitter(id, petsitter);
    }

    @DeleteMapping("/prestataires/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PostMapping(value = "/prestataires/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Prestataire televerserPhoto(@PathVariable Long id, @RequestParam("fichier") MultipartFile fichier) {
        return service.televerserPhoto(id, fichier);
    }

    @GetMapping("/prestataires/{id}/photo")
    public ResponseEntity<Resource> photo(@PathVariable Long id) {
        Resource photo = service.chargerPhoto(id);
        MediaType type = MediaTypeFactory.getMediaType(photo).orElse(MediaType.IMAGE_JPEG);
        return ResponseEntity.ok().contentType(type).body(photo);
    }
}
