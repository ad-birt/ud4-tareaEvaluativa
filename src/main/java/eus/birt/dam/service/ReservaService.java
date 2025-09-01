package eus.birt.dam.service;

import eus.birt.dam.domain.Pasajero;
import eus.birt.dam.domain.Reserva;
import eus.birt.dam.domain.Viaje;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDate;

public class ReservaService {
    private final EntityManagerFactory emf;

    public ReservaService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void crearReserva(Long pasajeroId, Long viajeId, int numeroPlazas) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Pasajero pasajero = em.find(Pasajero.class, pasajeroId);
            Viaje viaje = em.find(Viaje.class, viajeId);

            if (viaje == null || pasajero == null) {
                throw new IllegalArgumentException("Viaje o pasajero no encontrados.");
            }

            if (viaje.getPlazasDisponibles() < numeroPlazas) {
                throw new IllegalArgumentException("No hay suficientes plazas disponibles.");
            }

            Reserva reserva = new Reserva();
            reserva.setPasajero(pasajero);
            reserva.setViaje(viaje);
            reserva.setNumeroPlazasReservadas(numeroPlazas);
            reserva.setFechaReserva(LocalDate.now());

            viaje.setPlazasDisponibles(viaje.getPlazasDisponibles() - numeroPlazas);

            em.persist(reserva);
            em.merge(viaje);

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void cancelarReserva(Long reservaId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Buscar la reserva por ID
            Reserva reserva = em.find(Reserva.class, reservaId);
            if (reserva == null) {
                throw new IllegalArgumentException("Reserva no encontrada con ID: " + reservaId);
            }

            // Recuperar el viaje asociado y devolver las plazas
            Viaje viaje = reserva.getViaje();
            viaje.setPlazasDisponibles(viaje.getPlazasDisponibles() + reserva.getNumeroPlazasReservadas());

            // Eliminar la reserva
            em.remove(reserva);
            em.merge(viaje); // Actualizar las plazas disponibles del viaje

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
