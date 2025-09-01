package eus.birt.dam.service;

import eus.birt.dam.domain.Pasajero;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class PasajeroService {
    private final EntityManagerFactory emf;

    public PasajeroService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void crearPasajero(String nombre, String email) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Pasajero pasajero = new Pasajero();
            pasajero.setNombre(nombre);
            pasajero.setEmail(email);

            em.persist(pasajero);

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Pasajero> listarPasajeros() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Pasajero p", Pasajero.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void eliminarPasajero(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Pasajero pasajero = em.find(Pasajero.class, id);
            if (pasajero != null) {
                em.remove(pasajero);
            }

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
