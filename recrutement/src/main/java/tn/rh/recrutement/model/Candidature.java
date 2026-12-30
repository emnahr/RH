package tn.rh.recrutement.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Candidature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int offreId;
    private String nom;
    private String email;
    private String statut; // RECUE, ENTRETIEN, ACCEPTEE, REFUSEE
    private Integer noteEntretien;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOffreId() { return offreId; }
    public void setOffreId(int offreId) { this.offreId = offreId; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Integer getNoteEntretien() { return noteEntretien; }
    public void setNoteEntretien(Integer noteEntretien) { this.noteEntretien = noteEntretien; }
}
