package com.one.mx.empleados.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Contiene los campos opcionales que pueden modificarse en un empleado.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: DTO de solicitud.
 */
public record EmployeeUpdateRequest(
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 80) String firstName,
        @Size(max = 80) String secondName,
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 80) String paternalLastName,
        @Size(max = 80) String maternalLastName,
        @Min(0) @Max(150) Integer age,
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 30) String sex,
        @Past @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy") LocalDate dateOfBirth,
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 100) String position,
        Boolean active) {
}
