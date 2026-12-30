package tn.rh.integration.service;

import java.util.List;

import tn.rh.integration.model.Employe;

public interface EmployeService {
    List<Employe> lister();
    Employe trouver(int id);
    Employe ajouter(Employe e);
    Employe modifier(Employe e);
    boolean supprimer(int id);
}
