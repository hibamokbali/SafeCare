package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Client;
import com.safecare.Safecare_Back.repository.ClientRepository;
import com.safecare.Safecare_Back.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final MotDePasseService motDePasseService;

    public ClientService(
            ClientRepository clientRepository,
            UserRepository userRepository,
            MotDePasseService motDePasseService) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.motDePasseService = motDePasseService;
    }

    @Transactional(readOnly = true)
    public Client trouverParId(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Client introuvable : " + id));
    }

    @Transactional
    public Client trouverOuCreer(String nom, String prenom, String email, String telephone) {
        if (estVide(nom) || estVide(prenom) || estVide(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nom, prénom et email du client sont obligatoires");
        }
        String emailNettoye = email.trim();
        return clientRepository.findByEmailIgnoreCase(emailNettoye).orElseGet(() -> {
            verifierEmailLibre(emailNettoye);
            Client client = new Client();
            client.setNom(nom.trim());
            client.setPrenom(prenom.trim());
            client.setEmail(emailNettoye);
            client.setTelephone(telephone);
            return clientRepository.save(client);
        });
    }

    @Transactional
    public Client inscrire(Client donnees) {
        if (estVide(donnees.getNom()) || estVide(donnees.getPrenom()) || estVide(donnees.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nom, prénom et email sont obligatoires");
        }
        String email = donnees.getEmail().trim();
        // client invité (sans mot de passe) -> il peut créer son compte
        Client client = clientRepository.findByEmailIgnoreCase(email).orElse(null);
        if (client == null) {
            verifierEmailLibre(email);
            client = new Client();
        } else if (client.getMotDePasse() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un compte existe déjà avec cet email : connectez-vous");
        }
        client.setNom(donnees.getNom().trim());
        client.setPrenom(donnees.getPrenom().trim());
        client.setEmail(email);
        client.setTelephone(donnees.getTelephone());
        client.setMotDePasse(motDePasseService.hacher(donnees.getMotDePasse()));
        return clientRepository.save(client);
    }

    private void verifierEmailLibre(String email) {
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un compte existe déjà avec cet email");
        }
    }

    private boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}
