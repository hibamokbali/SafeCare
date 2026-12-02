# SafeCare : garde d'enfants et d'animaux en toute confiance

Projet d'intégration réalisé à l'ISET Charguia, en Scrum (3 sprints). SafeCare est une plateforme tunisienne qui met en relation des familles avec des **babysitters** et des **petsitters** vérifiés et évalués.

## Architecture

![Architecture n-tiers de SafeCare](docs/architecture.png)

- **Présentation** : une application Angular avec trois espaces (client, prestataire, administrateur), protégés par un guard
- **Métier** : une API REST Spring Boot organisée en couches (controllers, services, repositories), avec mots de passe chiffrés (BCrypt)
- **Données** : PostgreSQL, et un dossier `uploads` pour les documents et photos des prestataires
- **Services externes** : OpenStreetMap pour la carte, la géolocalisation du navigateur, et un serveur SMTP pour les e-mails de notification

## Fonctionnalités

- **Client** : recherche de prestataires, réservation, fiches enfants et animaux, messagerie, évaluation
- **Prestataire** : profil, documents, disponibilités, gestion des demandes, badge de qualification
- **Administrateur** : validation des comptes, sanctions, statistiques

## Structure du dépôt

| Dossier | Contenu |
|---|---|
| `backend/` | API REST Spring Boot |
| `frontend/` | Application Angular |
| `docs/` | Schéma d'architecture |

## Lancer le projet

**Back-end** : créer une base PostgreSQL `safeCare`, mettre les mots de passe (base et SMTP) dans `backend/src/main/resources/application-local.properties` (jamais sur GitHub), puis :
```bash
cd backend
./mvnw spring-boot:run
```

**Front-end** :
```bash
cd frontend
npm install
ng serve
```

## Équipe

**Hiba MEGUEBLI**, **Lina OUALI** et **Arij MANAI**, étudiantes à l'ISET Charguia
