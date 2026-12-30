package tn.rh.recrutement.service;

import java.util.List;

import tn.rh.recrutement.model.Candidature;

public interface CandidatureService {
    List<Candidature> lister();
    Candidature trouver(int id);
    Candidature ajouter(Candidature e);
    Candidature modifier(Candidature e);
    boolean supprimer(int id);
}
