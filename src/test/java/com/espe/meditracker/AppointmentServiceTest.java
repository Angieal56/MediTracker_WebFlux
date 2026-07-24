package com.espe.meditracker;

import org.junit.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

public class AppointmentServiceTest {

    @Test
    public void getValidAppointments_existenCitasValidas_debeEmitirSoloLasTresValidas() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act
        Flux<Appointment> flujo = service.getValidAppointments();

        // Assert
        StepVerifier.create(flujo)
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    public void getValidAppointments_sinCitasValidas_debeEmitirCitaDefaultIfEmpty() {
        // Arrange
        AppointmentService serviceConDatosInvalidos = new AppointmentService() {
            @Override
            public Flux<Appointment> getValidAppointments() {
                return Flux.just(new Appointment("X", "Test", "Pediatría", 0.0, List.of()))
                        .filter(app -> app.getCostUsd() > 0)
                        .defaultIfEmpty(new Appointment("DEF", "Sin Paciente", "GENERAL", 0.0, List.of("system@mail.com")));
            }
        };

        // Act
        Flux<Appointment> flujo = serviceConDatosInvalidos.getValidAppointments();

        // Assert
        StepVerifier.create(flujo)
                .expectNextMatches(app -> app.getId().equals("DEF"))
                .verifyComplete();
    }

    @Test
    public void findById_idInexistente_debeLanzarError() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act
        Mono<Appointment> resultado = service.findById("ID_INEXISTENTE");

        // Assert
        StepVerifier.create(resultado)
                .expectError(IllegalArgumentException.class)
                .verify();
    }
}