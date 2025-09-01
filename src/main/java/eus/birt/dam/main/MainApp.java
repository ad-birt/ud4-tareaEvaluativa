package eus.birt.dam.main;

import eus.birt.dam.domain.Conductor;
import eus.birt.dam.domain.Viaje;
import eus.birt.dam.service.ConductorService;
import eus.birt.dam.service.PasajeroService;
import eus.birt.dam.service.ReservaService;
import eus.birt.dam.service.ViajeService;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("viajesPU");
        ConductorService conductorService = new ConductorService(emf);
        ViajeService viajeService = new ViajeService(emf);
        PasajeroService pasajeroService = new PasajeroService(emf);
        ReservaService reservaService = new ReservaService(emf);

        try {
            boolean salir = false;
            while (!salir) {
                mostrarMenu();
                int opcion = leerEntero("Seleccione una opción: ");
                switch (opcion) {
                    case 1 -> crearConductor(conductorService);
                    case 2 -> crearViaje(viajeService,conductorService);
                    case 3 -> buscarViajesDisponibles(viajeService);
                    case 4 -> crearPasajero(pasajeroService);
                    case 5 -> crearReserva(reservaService);
                    case 6 -> cancelarReserva(reservaService);
                    case 7 -> listarViajes(viajeService);
                    case 8 -> {
                        System.out.println("Saliendo del sistema. ¡Hasta pronto!");
                        salir = true;
                    }
                    default -> System.out.println("Opción no válida. Inténtelo de nuevo.");
                }
            }
        } finally {
            emf.close();
            scanner.close();
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=== Menú de Gestión de Viajes Compartidos ===");
        System.out.println("1. Crear conductor");
        System.out.println("2. Crear viaje");
        System.out.println("3. Buscar viajes disponibles");
        System.out.println("4. Crear pasajero");
        System.out.println("5. Crear reserva");
        System.out.println("6. Cancelar reserva");
        System.out.println("7. Listar viajes");
        System.out.println("8. Salir");
    }

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextInt()) {
            System.out.print("Entrada inválida. Intente de nuevo: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.next().trim();
    }

    private static void crearConductor(ConductorService conductorService) {
        try {
            String nombre = leerTexto("Ingrese el nombre del conductor: ");
            String vehiculo = leerTexto("Ingrese el modelo del vehículo: ");
            conductorService.crearConductor(nombre, vehiculo);
            System.out.println("Conductor creado con éxito.");
        } catch (Exception e) {
            System.out.println("Error al crear el conductor: " + e.getMessage());
        }
    }

    private static void crearViaje(ViajeService viajeService, ConductorService conductorService) {
        try {
            String origen = leerTexto("Ingrese la ciudad de origen: ");
            String destino = leerTexto("Ingrese la ciudad de destino: ");

            // Pedir fecha en formato dd/MM/yyyy
            String fechaEntrada = leerTexto("Ingrese la fecha del viaje (dd/MM/yyyy): ");
            LocalDateTime fechaHora;
            try {
                fechaHora = LocalDate.parse(fechaEntrada, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    .atStartOfDay();
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Formato de fecha inválido. Use dd/MM/yyyy.");
            }

            // Pedir hora en formato HH:mm
            String horaEntrada = leerTexto("Ingrese la hora del viaje (HH:mm): ");
            try {
                LocalTime hora = LocalTime.parse(horaEntrada, DateTimeFormatter.ofPattern("HH:mm"));
                fechaHora = fechaHora.withHour(hora.getHour()).withMinute(hora.getMinute());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Formato de hora inválido. Use HH:mm.");
            }

            int plazas = leerEntero("Ingrese la cantidad de plazas disponibles: ");

            // Pedir el nombre del conductor
            String nombreConductor = leerTexto("Ingrese el nombre del conductor: ");
            Conductor conductor = buscarConductorPorNombre(nombreConductor, conductorService);
            if (conductor == null) {
                throw new IllegalArgumentException("No se encontró un conductor con el nombre: " + nombreConductor);
            }

            viajeService.crearViaje(origen, destino, fechaHora, plazas, conductor.getId());
            System.out.println("Viaje creado con éxito.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error al crear el viaje: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Ha ocurrido un error inesperado: " + e.getMessage());
        }
    }


    private static Conductor buscarConductorPorNombre(String nombre, ConductorService conductorService) {
        List<Conductor> conductores = conductorService.listarConductoresPorNombre(nombre);
        if (conductores.isEmpty()) {
            return null; // No se encontró ningún conductor
        } else if (conductores.size() == 1) {
            return conductores.get(0); // Solo un conductor coincide
        } else {
            System.out.println("Se encontraron varios conductores con el nombre: " + nombre);
            for (int i = 0; i < conductores.size(); i++) {
                System.out.printf("%d. %s (%s)%n", i + 1, conductores.get(i).getNombre(), conductores.get(i).getVehiculo());
            }
            int seleccion = leerEntero("Seleccione el número del conductor: ") - 1;
            return conductores.get(seleccion);
        }
    }


    private static void buscarViajesDisponibles(ViajeService viajeService) {
        try {
            String origen = leerTexto("Ingrese la ciudad de origen: ");
            String destino = leerTexto("Ingrese la ciudad de destino: ");

            // Pedir fecha mínima en formato dd/MM/yyyy
            String fechaEntrada = leerTexto("Ingrese la fecha mínima del viaje (dd/MM/yyyy): ");
            LocalDateTime fechaMinima;
            try {
                fechaMinima = LocalDate.parse(fechaEntrada, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    .atStartOfDay();
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Formato de fecha inválido. Use dd/MM/yyyy.");
            }

            // Buscar viajes con los filtros
            List<Viaje> viajes = viajeService.buscarViajes(origen, destino, fechaMinima);
            if (viajes.isEmpty()) {
                System.out.println("No se encontraron viajes disponibles.");
            } else {
                viajes.forEach(v -> System.out.printf(
                    "Viaje %d: %s -> %s el %s con %d plazas disponibles%n",
                    v.getId(), v.getCiudadOrigen(), v.getCiudadDestino(), v.getFechaHora(), v.getPlazasDisponibles()
                ));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error al buscar viajes disponibles: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Ha ocurrido un error inesperado: " + e.getMessage());
        }
    }

    private static void crearPasajero(PasajeroService pasajeroService) {
        try {
            String nombre = leerTexto("Ingrese el nombre del pasajero: ");
            String email = leerTexto("Ingrese el email del pasajero: ");
            pasajeroService.crearPasajero(nombre, email);
            System.out.println("Pasajero creado con éxito.");
        } catch (Exception e) {
            System.out.println("Error al crear el pasajero: " + e.getMessage());
        }
    }

    private static void crearReserva(ReservaService reservaService) {
        try {
            long pasajeroId = leerEntero("Ingrese el ID del pasajero: ");
            long viajeId = leerEntero("Ingrese el ID del viaje: ");
            int plazas = leerEntero("Ingrese la cantidad de plazas a reservar: ");
            reservaService.crearReserva(pasajeroId, viajeId, plazas);
            System.out.println("Reserva creada con éxito.");
        } catch (Exception e) {
            System.out.println("Error al crear la reserva: " + e.getMessage());
        }
    }

    private static void cancelarReserva(ReservaService reservaService) {
        try {
            long reservaId = leerEntero("Ingrese el ID de la reserva a cancelar: ");
            reservaService.cancelarReserva(reservaId);
            System.out.println("Reserva cancelada con éxito.");
        } catch (Exception e) {
            System.out.println("Error al cancelar la reserva: " + e.getMessage());
        }
    }

    private static void listarViajes(ViajeService viajeService) {
        try {
            List<Viaje> viajes = viajeService.listarViajes();
            if (viajes.isEmpty()) {
                System.out.println("No hay viajes disponibles.");
            } else {
                viajes.forEach(v -> System.out.printf("Viaje %d: %s -> %s el %s con %d plazas disponibles%n",
                        v.getId(), v.getCiudadOrigen(), v.getCiudadDestino(), v.getFechaHora(), v.getPlazasDisponibles()));
            }
        } catch (Exception e) {
            System.out.println("Error al listar viajes: " + e.getMessage());
        }
    }
}
