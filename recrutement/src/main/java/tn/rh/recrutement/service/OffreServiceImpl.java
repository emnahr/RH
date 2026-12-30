package tn.rh.recrutement.service;

import java.util.List;

import javax.persistence.EntityManager;

import tn.rh.recrutement.model.Offre;

public class OffreServiceImpl implements OffreService {

    @Override
    public List<Offre> lister() {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            return em.createQuery("SELECT x FROM Offre x", Offre.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Offre trouver(int id) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            return em.find(Offre.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public Offre ajouter(Offre e) {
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
    public Offre modifier(Offre e) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            em.getTransaction().begin();
            Offre resultat = em.merge(e);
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
            Offre e = em.find(Offre.class, id);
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
