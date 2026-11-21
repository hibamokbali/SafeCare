package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Animal;
import com.safecare.Safecare_Back.model.Client;
import com.safecare.Safecare_Back.repository.AnimalRepository;
import com.safecare.Safecare_Back.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final ClientRepository clientRepository;

    public AnimalService(AnimalRepository animalRepository, ClientRepository clientRepository) {
        this.animalRepository = animalRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Animal> listerParClient(Long clientId) {
        verifierClient(clientId);
        return animalRepository.findByClientId(clientId);
    }

    @Transactional(readOnly = true)
    public Animal trouverParId(Long id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal introuvable : " + id));
    }

    @Transactional
    public Animal ajouter(Long clientId, Animal animal) {
        Client client = verifierClient(clientId);
        animal.setId(null);
        animal.setClient(client);
        return animalRepository.save(animal);
    }

    @Transactional
    public Animal modifier(Long id, Animal donnees) {
        Animal animal = trouverParId(id);
        animal.setNom(donnees.getNom());
        animal.setEspece(donnees.getEspece());
        animal.setAge(donnees.getAge());
        animal.setBesoinsParticuliers(donnees.getBesoinsParticuliers());
        return animalRepository.save(animal);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!animalRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal introuvable : " + id);
        }
        animalRepository.deleteById(id);
    }

    private Client verifierClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable : " + clientId));
    }
}
