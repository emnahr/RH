package tn.rh.recrutement.service;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JPA {
    public static final EntityManagerFactory factory = Persistence.createEntityManagerFactory("rh");
}
