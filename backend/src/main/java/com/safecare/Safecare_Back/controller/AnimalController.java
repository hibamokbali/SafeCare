package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Animal;
import com.safecare.Safecare_Back.service.AnimalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AnimalController {

    private final AnimalService service;

    public AnimalController(AnimalService service) {
        this.service = service;
    }

    @GetMapping("/clients/{clientId}/animaux")
    public List<Animal> lister(@PathVariable Long clientId) {
        return service.listerParClient(clientId);
    }

    @GetMapping("/animaux/{id}")
    public Animal trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping("/clients/{clientId}/animaux")
    @ResponseStatus(HttpStatus.CREATED)
    public Animal ajouter(@PathVariable Long clientId, @Valid @RequestBody Animal animal) {
        return service.ajouter(clientId, animal);
    }

    @PutMapping("/animaux/{id}")
    public Animal modifier(@PathVariable Long id, @Valid @RequestBody Animal animal) {
        return service.modifier(id, animal);
    }

    @DeleteMapping("/animaux/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
