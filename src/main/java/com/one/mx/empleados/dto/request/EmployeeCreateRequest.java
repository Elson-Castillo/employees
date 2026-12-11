package com.one.mx.empleados.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Contiene los datos validados para registrar un empleado.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: DTO de solicitud.
 */
public record EmployeeCreateRequest(
        @NotBlank @Size(max = 80) String firstName,
        @Size(max = 80) String secondName,
        @NotBlank @Size(max = 80) String paternalLastName,
        @Size(max = 80) String maternalLastName,
        @NotNull @Min(0) @Max(150) Integer age,
        @NotBlank @Size(max = 30) String sex,
        @NotNull @Past @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy") LocalDate dateOfBirth,
        @NotBlank @Size(max = 100) String position,
        Boolean active) {
}
