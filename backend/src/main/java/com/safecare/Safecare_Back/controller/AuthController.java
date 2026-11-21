package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Administrateur;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.model.StatutCompte;
import com.safecare.Safecare_Back.model.User;
import com.safecare.Safecare_Back.repository.AdministrateurRepository;
import com.safecare.Safecare_Back.repository.ClientRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import com.safecare.Safecare_Back.repository.UserRepository;
import com.safecare.Safecare_Back.service.MotDePasseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ClientRepository clientRepository;
    private final PrestataireRepository prestataireRepository;
    private final AdministrateurRepository administrateurRepository;
    private final UserRepository userRepository;
    private final MotDePasseService motDePasseService;

    public AuthController(
            ClientRepository clientRepository,
            PrestataireRepository prestataireRepository,
            AdministrateurRepository administrateurRepository,
            UserRepository userRepository,
            MotDePasseService motDePasseService) {
        this.clientRepository = clientRepository;
        this.prestataireRepository = prestataireRepository;
        this.administrateurRepository = administrateurRepository;
        this.userRepository = userRepository;
        this.motDePasseService = motDePasseService;
    }

    public record ConnexionDemande(String email, String motDePasse, String role) {}

    public record ConnexionReponse(Long id, String nom, String prenom, String email, String telephone, String role) {}

    @PostMapping("/connexion")
    public ConnexionReponse connexion(@RequestBody ConnexionDemande demande) {
        if (demande.email() == null || demande.email().isBlank()
                || demande.motDePasse() == null || demande.motDePasse().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email et mot de passe obligatoires");
        }
        String email = demande.email().trim();
        // un email = un seul compte : le rôle se déduit du compte trouvé
        String role = demande.role() == null ? "" : demande.role().trim().toUpperCase();

        User utilisateur = switch (role) {
            case "PRESTATAIRE" -> prestataireRepository.findByEmailIgnoreCase(email).orElse(null);
            case "ADMIN", "ADMINISTRATEUR" -> administrateurRepository.findByEmailIgnoreCase(email).orElse(null);
            case "CLIENT" -> clientRepository.findByEmailIgnoreCase(email).orElse(null);
            default -> userRepository.findByEmailIgnoreCase(email).orElse(null);
        };

        if (utilisateur == null
                || !motDePasseService.correspond(demande.motDePasse(), utilisateur.getMotDePasse())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
        }
        // EN_ATTENTE peut se connecter, REFUSE non
        if (utilisateur instanceof Prestataire p && p.getStatutCompte() == StatutCompte.REFUSE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Votre compte a été refusé par l'administrateur");
        }
        String roleTrouve = utilisateur instanceof Administrateur ? "ADMIN"
                : utilisateur instanceof Prestataire ? "PRESTATAIRE" : "CLIENT";
        return new ConnexionReponse(utilisateur.getId(), utilisateur.getNom(), utilisateur.getPrenom(),
                utilisateur.getEmail(), utilisateur.getTelephone(), roleTrouve);
    }
}
