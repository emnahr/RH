# Recrutement et intégration RH

Application distribuée qui suit un candidat depuis sa candidature jusqu'à son intégration comme employé. Projet SOA et Services Web, 3ème année LI.

## Le problème
Sans outil commun, les RH, l'informatique et l'administration ressaisissent les mêmes informations. Conséquences : des candidatures perdues, une embauche non transmise, un nouvel employé sans compte ni ordinateur, des doublons.

## La solution
- Les RH publient des offres, enregistrent les candidatures et les entretiens.
- Une seule requête d'embauche crée le matricule et la fiche employé, sans ressaisie.
- L'équipe d'intégration suit le compte, les accès et le matériel.
- Une relance après une panne ne crée pas de doublon.

## L'intérêt technique
L'entreprise possède un ancien système du personnel en **SOAP**, dont le contrat (WSDL) ne change pas. Les nouveaux services **REST** cohabitent avec lui sans le réécrire.

## Architecture

```mermaid
flowchart LR
    U[RH / Postman] -->|REST JSON| R[recrutement]
    U -->|REST JSON| I[integration]
    R -->|SOAP XML| P[personnel]
    R -->|REST JSON| I
    R --> DB1[(recrutement_db)]
    I --> DB2[(integration_db)]
    P --> DB3[(personnel_db)]
```

| Service | Type | Rôle | Persistance |
|---|---|---|---|
| recrutement | REST (Jersey) | Offres, candidatures, entretien, embauche | JPA/Hibernate |
| integration | REST (Jersey) | Employés, compte, accès, matériel | JPA/Hibernate |
| personnel | SOAP (JAX-WS) | Ancien système : attribue le matricule | JDBC |

Chaque service possède sa base et ne lit jamais celle d'un autre.

Dans chaque service REST : **resource** (reçoit HTTP, choisit le code) → **service** (logique et accès aux données) → **model** (entités). Dans `recrutement`, le package `soap` contient la copie du contrat du service `personnel`.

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

Exemple, `POST http://localhost:8081/recrutement/api/candidatures` :

```json
{ "offreId": 1, "nom": "Sarra Ali", "email": "sarra@mail.tn" }
```

Codes utilisés : 200, 201, 400, 404, 500.

## Limites actuelles
- Pas d'authentification.
- Pas d'événements ni de notifications.
- Le compte, les accès et le matériel sont simulés par des cases vrai/faux.
- Une même personne peut postuler deux fois à la même offre.

# Installation et utilisation

## 1. À installer
- **JDK 1.8** (Java 8, pas une version plus récente)
- **Eclipse IDE for Enterprise Java** (Maven inclus)
- **Apache Tomcat 8.0**
- **XAMPP**, **Postman**, **Git**

## 2. Récupérer le projet
Dans Git Bash, avec l'adresse copiée depuis le bouton **Code** de GitHub :

    cd /c/
    git clone <adresse-du-depot> rh-recrutement-integration

(Si vous avez un zip : clic droit > **Extraire tout**. Ne pas travailler à l'intérieur du zip.)

## 3. Créer les bases
1. XAMPP : démarrer **Apache** et **MySQL**.
2. Ouvrir http://localhost/phpmyadmin, onglet **SQL**.
3. Coller le contenu de `database.sql`, puis **Exécuter**.

## 4. Importer dans Eclipse
1. **File > Import > Maven > Existing Maven Projects**.
2. **Root Directory** : `C:\rh-recrutement-integration`.
3. Cocher les 3 `pom.xml`, puis **Finish**.
4. Attendre la fin des téléchargements (internet nécessaire).
5. Sélectionner les 3 projets > clic droit > **Maven > Update Project**.
6. L'onglet **Problems** ne doit contenir aucune erreur.

## 5. Configurer Tomcat
1. **Window > Show View > Servers**.
2. Clic droit > **New > Server > Apache > Tomcat v8.0**, choisir le dossier Tomcat et le JDK 1.8.
3. Double-clic sur le serveur > **Ports** : HTTP/1.1 = **8081**, puis Ctrl+S et fermer l'onglet.
4. Clic droit sur le serveur > **Add and Remove** : ajouter `recrutement` et `integration` seulement.

## 6. Lancer (dans cet ordre)
1. MySQL (XAMPP).
2. `personnel` > `src/main/java` > `tn.rh.paie` > `SOAPPublisher.java` > **Run As > Java Application**. Ne pas l'arrêter.
3. Clic droit sur le serveur > **Start**.
4. Vérifier les 3 URL du tableau.

## 7. Tester
Postman : **Import** > `RH.postman_collection.json`. Exécuter les requêtes **1 à 13 dans l'ordre**.

La requête 7 doit répondre 400 et la requête 4 doit répondre 404 : c'est voulu.

Les requêtes supposent des bases vides. Pour repartir de zéro : arrêter Tomcat et le SOAP, exécuter

    DROP DATABASE recrutement_db;
    DROP DATABASE integration_db;
    DROP DATABASE personnel_db;

puis de nouveau `database.sql`.

## 8. Erreurs fréquentes
| Erreur | Solution |
|---|---|
| `impossible de trouver ou charger la classe principale java.base...` | Double-clic serveur > **Open launch configuration** > **Arguments** : supprimer `--add-opens ...` dans VM arguments |
| `does not contain any root resource classes` | Arrêter Tomcat, **Maven > Update Project**, **Project > Clean**, clic droit serveur > **Clean**, **Start** |
| Erreur 500 sur la première requête | Vérifier MySQL et les bases, puis redémarrer Tomcat |
| Erreur 500 sur l'embauche | Vérifier que `SOAPPublisher` tourne et que `integration` est déployé |
| `Address already in use` | Un ancien programme tourne encore : l'arrêter (carré rouge dans la Console) |

Pour toute autre erreur, chercher la dernière ligne `Caused by` dans la Console.

## Travailler à deux
Avant de commencer : `git pull`. Après un changement testé :

    git add .
    git commit -m "Description du changement"
    git push