package eus.birt.dam.service;

import eus.birt.dam.domain.Conductor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class ConductorService {
    private final EntityManagerFactory emf;

    public ConductorService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void crearConductor(String nombre, String vehiculo) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Conductor conductor = new Conductor();
            conductor.setNombre(nombre);
            conductor.setVehiculo(vehiculo);

            em.persist(conductor);

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Conductor> listarConductores() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Conductor c", Conductor.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void eliminarConductor(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Conductor conductor = em.find(Conductor.class, id);
            if (conductor != null) {
                em.remove(conductor);
            }

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
    
    public List<Conductor> listarConductoresPorNombre(String nombre) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Conductor c WHERE c.nombre = :nombre", Conductor.class)
                .setParameter("nombre", nombre)
                .getResultList();
        } finally {
            em.close();
        }
    }

}
