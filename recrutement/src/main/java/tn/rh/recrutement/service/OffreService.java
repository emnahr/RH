package tn.rh.recrutement.service;

import java.util.List;

import tn.rh.recrutement.model.Offre;

public interface OffreService {
    List<Offre> lister();
    Offre trouver(int id);
    Offre ajouter(Offre e);
    Offre modifier(Offre e);
    boolean supprimer(int id);
}
