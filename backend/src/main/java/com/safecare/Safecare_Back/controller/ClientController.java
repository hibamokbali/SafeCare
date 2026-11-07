package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Client;
import com.safecare.Safecare_Back.service.ClientService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // Trouve le client par email, ou le crée s'il n'existe pas
    @PostMapping
    public Client identifier(@RequestBody Client c) {
        return clientService.trouverOuCreer(c.getNom(), c.getPrenom(), c.getEmail(), c.getTelephone());
    }
}
