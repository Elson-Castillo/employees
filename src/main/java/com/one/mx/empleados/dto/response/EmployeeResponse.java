package com.one.mx.empleados.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Representa los datos de un empleado devueltos por la API.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: DTO de respuesta.
 */
public record EmployeeResponse(
        Long id,
        String firstName,
        String secondName,
        String paternalLastName,
        String maternalLastName,
        Integer age,
        String sex,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy") LocalDate dateOfBirth,
        String position,
        Instant createdAt,
        boolean active) {
}
