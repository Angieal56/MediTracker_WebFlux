package com.espe.meditracker;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Service
public class AppointmentService {

    // 5 citas en memoria: 3 válidas y 2 inválidas (A2 con costo 0, A3 sin correos)
    private final List<Appointment> mockData = Arrays.asList(
            new Appointment("A1", "Carlos Pérez", "Cardiologia", 45.0, List.of("carlos@mail.com")),
            new Appointment("A2", "Ana Gómez", "Pediatría", 0.0, List.of("ana@mail.com")),
            new Appointment("A3", "Luis Torres", "Dermatología", 35.0, List.of()),
            new Appointment("A4", "María López", "Neurología", 60.0, List.of("maria@mail.com")),
            new Appointment("A5", "Jorge Ruiz", "Ginecología", 50.0, List.of("jorge@mail.com"))
    );

    public Flux<Appointment> getValidAppointments() {
        return Flux.fromIterable(mockData)
                // Justificación filter: Filtra las citas para dejar pasar solo aquellas que cumplen la regla de negocio (costUsd > 0 y notifyEmails no vacía).
                .filter(app -> app.getCostUsd() != null && app.getCostUsd() > 0
                        && app.getNotifyEmails() != null && !app.getNotifyEmails().isEmpty())
                // Justificación map: Transforma cada cita válida emitida por el flujo convirtiendo el campo de especialidad a mayúsculas, de forma no bloqueante.
                .map(app -> new Appointment(
                        app.getId(),
                        app.getPatientName(),
                        app.getSpecialty().toUpperCase(),
                        app.getCostUsd(),
                        app.getNotifyEmails()
                ))
                // Justificación defaultIfEmpty: Si después de aplicar el filtro el flujo resulta estar vacío, emite una cita genérica por defecto.
                .defaultIfEmpty(new Appointment("DEF", "Sin Paciente", "GENERAL", 0.0, List.of("system@mail.com")));
    }

    public Mono<Appointment> findById(String id) {
        return getValidAppointments()
                .filter(app -> app.getId().equalsIgnoreCase(id))
                .next()
                // Justificación switchIfEmpty: Retorna un error reactivo Mono.error en caso de no encontrar el ID, evitando el uso de block() o verificación imperativa.
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Cita no encontrada con ID: " + id)));
    }
}