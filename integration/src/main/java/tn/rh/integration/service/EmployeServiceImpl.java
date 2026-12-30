package tn.rh.integration.service;

import java.util.List;

import javax.persistence.EntityManager;

import tn.rh.integration.model.Employe;

public class EmployeServiceImpl implements EmployeService {

    @Override
    public List<Employe> lister() {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            return em.createQuery("SELECT x FROM Employe x", Employe.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Employe trouver(int id) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            return em.find(Employe.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public Employe ajouter(Employe e) {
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
    public Employe modifier(Employe e) {
        EntityManager em = JPA.factory.createEntityManager();
        try {
            em.getTransaction().begin();
            Employe resultat = em.merge(e);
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
            Employe e = em.find(Employe.class, id);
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
