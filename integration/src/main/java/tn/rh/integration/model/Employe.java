package tn.rh.integration.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Employe {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true)
    private int candidatureId;
    private String matricule;
    private String nom;
    private String email;
    private String poste;
    private boolean compte;
    private boolean acces;
    private boolean materiel;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCandidatureId() { return candidatureId; }
    public void setCandidatureId(int candidatureId) { this.candidatureId = candidatureId; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    public boolean isCompte() { return compte; }
    public void setCompte(boolean compte) { this.compte = compte; }
    public boolean isAcces() { return acces; }
    public void setAcces(boolean acces) { this.acces = acces; }
    public boolean isMateriel() { return materiel; }
    public void setMateriel(boolean materiel) { this.materiel = materiel; }
}
