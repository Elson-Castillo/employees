package com.one.mx.empleados.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Describe el error devuelto por la API cuando una solicitud no puede procesarse.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: DTO de respuesta de error.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<ApiFieldError> fieldErrors) {

    /**
     * Describe un error de validación asociado a un campo.
     *
     * @author ISC Elson Jair Castillo R.
     * @implNote Tipo de clase: DTO de detalle de error.
     */
    public record ApiFieldError(String field, String message) {
    }
}
