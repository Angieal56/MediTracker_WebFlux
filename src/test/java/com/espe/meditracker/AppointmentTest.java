package com.espe.meditracker;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppointmentTest {

    @Test
    public void getters_condicionValida_debenRetornarValoresDelConstructor() {
        // Arrange
        List<String> emails = List.of("test@mail.com");
        Appointment app = new Appointment("1", "Juan", "Pediatria", 30.0, emails);

        // Act & Assert
        assertEquals("1", app.getId());
        assertEquals("Juan", app.getPatientName());
        assertEquals("Pediatria", app.getSpecialty());
        assertEquals(Double.valueOf(30.0), app.getCostUsd());
        assertEquals(emails, app.getNotifyEmails());
    }

    @Test
    public void notifyEmails_modificacionListaOriginal_debeGarantizarCopiaDefensiva() {
        // Arrange
        List<String> originalEmails = new ArrayList<>();
        originalEmails.add("correo1@mail.com");

        Appointment app = new Appointment("1", "Juan", "Pediatria", 30.0, originalEmails);

        // Act
        originalEmails.add("correo2@mail.com");

        // Assert
        assertEquals(1, app.getNotifyEmails().size());
        assertNotSame(originalEmails, app.getNotifyEmails());
    }
}