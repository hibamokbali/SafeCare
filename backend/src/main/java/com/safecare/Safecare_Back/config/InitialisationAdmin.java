package com.safecare.Safecare_Back.config;

import com.safecare.Safecare_Back.model.Administrateur;
import com.safecare.Safecare_Back.repository.AdministrateurRepository;
import com.safecare.Safecare_Back.repository.UserRepository;
import com.safecare.Safecare_Back.service.MotDePasseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// crée l'admin au démarrage s'il n'existe pas (pas d'inscription pour l'admin)
@Slf4j
@Component
public class InitialisationAdmin implements CommandLineRunner {

    private final AdministrateurRepository administrateurRepository;
    private final UserRepository userRepository;
    private final MotDePasseService motDePasseService;

    public InitialisationAdmin(
            AdministrateurRepository administrateurRepository,
            UserRepository userRepository,
            MotDePasseService motDePasseService) {
        this.administrateurRepository = administrateurRepository;
        this.userRepository = userRepository;
        this.motDePasseService = motDePasseService;
    }

    @Value("${safecare.admin.email:safecare.tn@gmail.com}")
    private String email;

    @Value("${safecare.admin.mot-de-passe:admin123}")
    private String motDePasse;

    @Override
    public void run(String... args) {
        if (administrateurRepository.count() > 0) return;
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            log.warn("Admin non créé : l'email {} est déjà utilisé par un autre compte", email);
            return;
        }
        Administrateur admin = new Administrateur();
        admin.setNom("SafeCare");
        admin.setPrenom("Administrateur");
        admin.setEmail(email);
        admin.setMotDePasse(motDePasseService.hacher(motDePasse));
        administrateurRepository.save(admin);
        log.info("Compte administrateur créé : {}", email);
    }
}
