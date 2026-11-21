package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Notification;
import com.safecare.Safecare_Back.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Notification> lister(@RequestParam Long destinataireId) {
        return service.listerPourDestinataire(destinataireId);
    }
}
