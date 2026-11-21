package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.*;
import com.safecare.Safecare_Back.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import java.util.ArrayList;
import java.util.List;

@Service
public class PrestataireService {

    private final PrestataireRepository prestataireRepository;
    private final BabysitterRepository babysitterRepository;
    private final PetsitterRepository petsitterRepository;
    private final ReservationRepository reservationRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final MotDePasseService motDePasseService;

    public PrestataireService(
            PrestataireRepository prestataireRepository,
            BabysitterRepository babysitterRepository,
            PetsitterRepository petsitterRepository,
            ReservationRepository reservationRepository,
            ConversationRepository conversationRepository,
            UserRepository userRepository,
            MotDePasseService motDePasseService) {
        this.prestataireRepository = prestataireRepository;
        this.babysitterRepository = babysitterRepository;
        this.petsitterRepository = petsitterRepository;
        this.reservationRepository = reservationRepository;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.motDePasseService = motDePasseService;
    }

    // liste publique : comptes APPROUVE seulement + filtres ville, type, tarif max
    @Transactional(readOnly = true)
    public List<Prestataire> rechercher(String ville, String type, Double tarifMax) {
        List<Prestataire> liste;
        if (type == null || type.isBlank()) {
            liste = prestataireRepository.findAll();
        } else if (type.equalsIgnoreCase("babysitter")) {
            liste = new ArrayList<>(babysitterRepository.findAll());
        } else if (type.equalsIgnoreCase("petsitter")) {
            liste = new ArrayList<>(petsitterRepository.findAll());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Type inconnu : utilise 'babysitter' ou 'petsitter'");
        }
        if (tarifMax != null && tarifMax <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le tarif maximum doit être positif");
        }
        String villeCherchee = (ville == null || ville.isBlank()) ? null : ville.trim();
        return liste.stream()
                .filter(p -> p.getStatutCompte() == StatutCompte.APPROUVE)
                .filter(p -> villeCherchee == null || villeCherchee.equalsIgnoreCase(p.getVille()))
                .filter(p -> tarifMax == null || p.getTarifHoraire() <= tarifMax)
                .toList();
    }

    @Transactional(readOnly = true)
    public Prestataire trouverParId(Long id) {
        return prestataireRepository.findById(id)
                .orElseThrow(() -> introuvable(id));
    }

    @Transactional(readOnly = true)
    public List<Prestataire> listerTous() {
        return prestataireRepository.findAll();
    }

    @Transactional
    public Babysitter ajouterBabysitter(Babysitter babysitter) {
        preparerInscription(babysitter);
        return babysitterRepository.save(babysitter);
    }

    @Transactional
    public Petsitter ajouterPetsitter(Petsitter petsitter) {
        preparerInscription(petsitter);
        return petsitterRepository.save(petsitter);
    }

    private void preparerInscription(Prestataire p) {
        p.setId(null);
        verifierEmailLibre(p.getEmail(), null);
        p.setEmail(p.getEmail().trim());
        p.setMotDePasse(motDePasseService.hacher(p.getMotDePasse()));
        p.setStatutCompte(StatutCompte.EN_ATTENTE);
        p.setPenalite(0);
        p.setNoteMoyenne(0);
        p.getCriteres().clear();
        initialiserCriteres(p);
        p.calculerScore();
        p.attribuerBadge();
    }

    @Transactional
    public Babysitter modifierBabysitter(Long id, Babysitter donnees) {
        Babysitter babysitter = babysitterRepository.findById(id)
                .orElseThrow(() -> introuvable(id));
        copierChampsCommuns(babysitter, donnees);
        babysitter.setNbEnfantsMax(donnees.getNbEnfantsMax());
        babysitter.setPremiersSecours(donnees.isPremiersSecours());
        return babysitterRepository.save(babysitter);
    }

    @Transactional
    public Petsitter modifierPetsitter(Long id, Petsitter donnees) {
        Petsitter petsitter = petsitterRepository.findById(id)
                .orElseThrow(() -> introuvable(id));
        copierChampsCommuns(petsitter, donnees);
        petsitter.setTypesAnimaux(donnees.getTypesAnimaux());
        petsitter.setPossedeJardin(donnees.isPossedeJardin());
        return petsitterRepository.save(petsitter);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!prestataireRepository.existsById(id)) {
            throw introuvable(id);
        }
        if (reservationRepository.existsByPrestataireId(id)
                || conversationRepository.existsByPrestataireId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer ce prestataire : il a des réservations ou des conversations");
        }
        prestataireRepository.deleteById(id);
    }

    // grille : babysitter 6 critères, petsitter 4 critères (17 pts au total)
    public void initialiserCriteres(Prestataire p) {
        if (!p.getCriteres().isEmpty()) return;
        List<CritereScore> grille = (p instanceof Babysitter)
                ? List.of(new CritereScore("Expérience professionnelle", 3),
                          new CritereScore("Diplôme obtenu", 3),
                          new CritereScore("Formation médicale", 3),
                          new CritereScore("Secourisme", 2),
                          new CritereScore("Langues parlées", 3),
                          new CritereScore("Tranches d'âge maîtrisées", 3))
                : List.of(new CritereScore("Certification vétérinaire", 5),
                          new CritereScore("Expérience avec les animaux", 4),
                          new CritereScore("Types d'animaux maîtrisés", 4),
                          new CritereScore("Premiers secours animaux", 4));
        for (CritereScore c : grille) {
            c.setPrestataire(p);
            p.getCriteres().add(c);
        }
    }

    @Transactional
    public Prestataire consulterScore(Long id) {
        Prestataire p = trouverParId(id);
        if (p.getCriteres().isEmpty()) {   // inscrit avant le sprint 3
            initialiserCriteres(p);
            p.calculerScore();
            p.attribuerBadge();
            prestataireRepository.save(p);
        }
        return p;
    }

    // le statut et le mot de passe ne changent pas ici
    private void copierChampsCommuns(Prestataire cible, Prestataire source) {
        if (source.getEmail() != null && !source.getEmail().trim().equalsIgnoreCase(cible.getEmail())) {
            verifierEmailLibre(source.getEmail(), cible.getId());
            cible.setEmail(source.getEmail().trim());
        }
        cible.setNom(source.getNom());
        cible.setPrenom(source.getPrenom());
        cible.setTelephone(source.getTelephone());
        cible.setVille(source.getVille());
        cible.setTarifHoraire(source.getTarifHoraire());
        cible.setDescription(source.getDescription());
        cible.setLatitude(source.getLatitude());
        cible.setLongitude(source.getLongitude());
    }

    @Value("${safecare.upload-dir:uploads}")
    private String dossierBase;

    // photo de profil : enregistrée dans uploads/{id}/, le chemin est gardé dans photo
    @Transactional
    public Prestataire televerserPhoto(Long id, MultipartFile fichier) {
        Prestataire p = trouverParId(id);
        if (fichier.isEmpty() || fichier.getContentType() == null || !fichier.getContentType().startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La photo doit être une image (JPG ou PNG)");
        }
        String nom = fichier.getOriginalFilename() == null ? "photo.jpg" : Paths.get(fichier.getOriginalFilename()).getFileName().toString();
        String extension = nom.contains(".") ? nom.substring(nom.lastIndexOf('.')) : ".jpg";
        String nomStocke = "photo-" + UUID.randomUUID() + extension;
        try {
            Path dossier = Paths.get(dossierBase).toAbsolutePath().normalize().resolve(String.valueOf(id));
            Files.createDirectories(dossier);
            Files.copy(fichier.getInputStream(), dossier.resolve(nomStocke), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Enregistrement de la photo impossible", e);
        }
        p.setPhoto(id + "/" + nomStocke);
        return prestataireRepository.save(p);
    }

    @Transactional(readOnly = true)
    public Resource chargerPhoto(Long id) {
        Prestataire p = trouverParId(id);
        if (p.getPhoto() == null || p.getPhoto().startsWith("images/") || p.getPhoto().startsWith("http")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pas de photo déposée");
        }
        try {
            Path base = Paths.get(dossierBase).toAbsolutePath().normalize();
            Path fichier = base.resolve(p.getPhoto()).normalize();
            Resource resource = new UrlResource(fichier.toUri());
            if (!fichier.startsWith(base) || !resource.exists()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo introuvable");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Chemin invalide", e);
        }
    }

    private void verifierEmailLibre(String email, Long idActuel) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'email est obligatoire");
        }
        userRepository.findByEmailIgnoreCase(email.trim()).ifPresent(u -> {
            if (!u.getId().equals(idActuel)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Un compte existe déjà avec cet email");
            }
        });
    }

    private ResponseStatusException introuvable(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + id);
    }
}
