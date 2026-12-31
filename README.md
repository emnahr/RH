# Recrutement et intégration RH

Application distribuée qui suit un candidat depuis sa candidature jusqu'à son intégration comme employé. Projet SOA et Services Web, 3ème année LI.

## Le problème
Sans outil commun, les RH, l'informatique et l'administration ressaisissent les mêmes informations. Conséquences : des candidatures perdues, une embauche non transmise, un nouvel employé sans compte ni ordinateur, des doublons.

## La solution
- Les RH publient des offres, enregistrent les candidatures et les entretiens.
- Une seule requête d'embauche crée le matricule et la fiche employé, sans ressaisie.
- L'équipe d'intégration suit le compte, les accès et le matériel.
- Une relance après une panne ne crée pas de doublon.
- Chaque service a son dashboard web.

## L'intérêt technique
L'entreprise possède un ancien système du personnel en **SOAP**, dont le contrat (WSDL) ne change pas. Les nouveaux services **REST** cohabitent avec lui sans le réécrire.

## Architecture

```mermaid
flowchart LR
    U[RH / Navigateur / Postman] -->|REST JSON| R[recrutement]
    U -->|REST JSON| I[integration]
    U -->|HTTP, lecture seule| P[personnel]
    R -->|SOAP XML| P
    R -->|REST JSON| I
    R --> DB1[(recrutement_db)]
    I --> DB2[(integration_db)]
    P --> DB3[(personnel_db)]
```

| Service | Type | Rôle | Persistance |
|---|---|---|---|
| recrutement | REST (Jersey) | Offres, candidatures, entretien, embauche | JPA/Hibernate |
| integration | REST (Jersey) | Employés, compte, accès, matériel | JPA/Hibernate |
| personnel | SOAP (JAX-WS) + dashboard HTTP | Ancien système : attribue le matricule | JDBC |

Chaque service possède sa base et ne lit jamais celle d'un autre.

Dans chaque service REST : **resource** (reçoit HTTP, choisit le code) → **service** (logique et accès aux données) → **model** (entités). Dans `recrutement`, le package `soap` contient la copie du contrat du service `personnel`.

Dans `personnel`, `DashboardServer` sert une page en lecture seule, lancée par `SOAPPublisher`. Le contrat SOAP (WSDL) reste inchangé.

## Interfaces web

| Service | URL | Contenu |
|---|---|---|
| recrutement | http://localhost:8081/recrutement/ | Indicateurs, pipeline, offres, candidatures, embauche |
| integration | http://localhost:8081/integration/ | Avancement par tâche et par employé |
| personnel | http://localhost:8889/ | Dossiers en lecture seule, répartition par poste, lien WSDL |

## Flux des données

```mermaid
stateDiagram-v2
    [*] --> RECUE : candidature
    RECUE --> ENTRETIEN : entretien noté
    RECUE --> REFUSEE
    ENTRETIEN --> REFUSEE
    ENTRETIEN --> ACCEPTEE : embauche réussie
```

1. Les RH créent une offre : `POST /offres`.
2. Un candidat postule : `POST /candidatures` (statut RECUE).
3. Les RH notent l'entretien : `PUT /candidatures/{id}` (statut ENTRETIEN).
4. Les RH embauchent : `POST /candidatures/{id}/embauche`.
5. L'équipe d'intégration coche compte, accès, matériel : `PUT /employes/{id}`.

### L'embauche en détail (flux critique)

```mermaid
sequenceDiagram
    participant RH
    participant R as recrutement
    participant P as personnel (SOAP)
    participant I as integration
    RH->>R: POST /candidatures/{id}/embauche
    R->>R: statut = ENTRETIEN ?
    R->>P: creerDossier(id, nom, email, poste)
    P-->>R: matricule EMP-n
    R->>I: POST /employes
    I-->>R: 201 (ou 200 si déjà créé)
    R->>R: statut = ACCEPTEE
    R-->>RH: 200
```

| Cas d'échec | Résultat |
|---|---|
| Candidature inexistante | 404 |
| Pas d'entretien | 400 |
| SOAP ou integration arrêté | 500, le statut reste ENTRETIEN, on peut relancer |
| Relance après un échec partiel | Même matricule, pas de second employé (`candidatureId` unique) |

## API

| Service | Méthode et chemin (après `/api`) |
|---|---|
| recrutement | GET, POST `/offres` ; GET, PUT, DELETE `/offres/{id}` |
| recrutement | GET, POST `/candidatures` ; GET, PUT, DELETE `/candidatures/{id}` |
| recrutement | POST `/candidatures/{id}/embauche` |
| integration | GET, POST `/employes` ; GET, PUT, DELETE `/employes/{id}` |
| personnel (port 8889, pour le dashboard) | GET `/dossiers` |

Exemple, `POST http://localhost:8081/recrutement/api/candidatures` :

```json
{ "offreId": 1, "nom": "Sarra Ali", "email": "sarra@mail.tn" }
```

Codes utilisés : 200, 201, 400, 404, 500.

## Limites actuelles
- Pas d'authentification, y compris sur les dashboards (celui de `personnel` n'est accessible que depuis la machine locale).
- Pas d'événements ni de notifications.
- Le compte, les accès et le matériel sont simulés par des cases vrai/faux.
- Une même personne peut postuler deux fois à la même offre.

## Installation et lancement

Prérequis : JDK 1.8, Maven, Apache Tomcat 8.0 et MySQL.

1. Exécuter `database.sql` pour créer les trois bases.
2. Importer les trois projets Maven.
3. Lancer `tn.rh.paie.SOAPPublisher` (service SOAP et dashboard `personnel`).
4. Déployer `recrutement` et `integration` sur Tomcat, port 8081.

Le contrat SOAP est disponible à l'adresse http://localhost:8888/ws/personnel?wsdl

## Tests

La collection `RH.postman_collection.json` couvre le parcours complet et les cas d'erreur. Exécuter les requêtes dans l'ordre, sur des bases vides.
