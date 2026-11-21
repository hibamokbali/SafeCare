package com.safecare.Safecare_Back.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MotDePasseService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String hacher(String clair) {
        if (clair == null || clair.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le mot de passe doit contenir au moins 6 caractères");
        }
        return encoder.encode(clair);
    }

    public boolean correspond(String clair, String hache) {
        return clair != null && hache != null && encoder.matches(clair, hache);
    }
}