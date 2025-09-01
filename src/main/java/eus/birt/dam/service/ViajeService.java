package eus.birt.dam.service;

import eus.birt.dam.domain.Conductor;
import eus.birt.dam.domain.Viaje;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDateTime;
import java.util.List;

public class ViajeService {
    private final EntityManagerFactory emf;

    public ViajeService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void crearViaje(String ciudadOrigen, String ciudadDestino, LocalDateTime fechaHora, int plazasDisponibles, Long conductorId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Conductor conductor = em.find(Conductor.class, conductorId);
            if (conductor == null) {
                throw new IllegalArgumentException("El conductor con ID " + conductorId + " no existe.");
            }

            Viaje viaje = new Viaje();
            viaje.setCiudadOrigen(ciudadOrigen);
            viaje.setCiudadDestino(ciudadDestino);
            viaje.setFechaHora(fechaHora);
            viaje.setPlazasDisponibles(plazasDisponibles);
            viaje.setConductor(conductor);

            em.persist(viaje);

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Viaje> listarViajes() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Viaje v", Viaje.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Viaje> buscarViajes(String ciudadOrigen, String ciudadDestino, LocalDateTime fechaMinima) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT v FROM Viaje v WHERE v.ciudadOrigen = :origen AND v.ciudadDestino = :destino AND v.fechaHora >= :fecha AND v.plazasDisponibles > 0",
                    Viaje.class)
                .setParameter("origen", ciudadOrigen)
                .setParameter("destino", ciudadDestino)
                .setParameter("fecha", fechaMinima)
                .getResultList();
        } finally {
            em.close();
        }
    }

    public void eliminarViaje(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Viaje viaje = em.find(Viaje.class, id);
            if (viaje != null) {
                em.remove(viaje);
            }

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
