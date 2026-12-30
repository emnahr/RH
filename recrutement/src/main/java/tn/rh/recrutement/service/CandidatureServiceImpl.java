package tn.rh.recrutement.service;

import java.util.List;

import javax.persistence.EntityManager;

import tn.rh.recrutement.model.Candidature;

public class CandidatureServiceImpl implements CandidatureService {

    @Override
    public List<Candidature> lister() {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            return em.createQuery("SELECT x FROM Candidature x", Candidature.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Candidature trouver(int id) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            return em.find(Candidature.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public Candidature ajouter(Candidature e) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(e);
            em.getTransaction().commit();
            return e;
        } finally {
            em.close();
        }
    }

    @Override
    public Candidature modifier(Candidature e) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            em.getTransaction().begin();
            Candidature resultat = em.merge(e);
            em.getTransaction().commit();
            return resultat;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean supprimer(int id) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            Candidature e = em.find(Candidature.class, id);
            if (e == null) return false;
            em.getTransaction().begin();
            em.remove(e);
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }
}
