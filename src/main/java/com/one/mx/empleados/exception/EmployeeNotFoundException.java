package com.one.mx.empleados.exception;

/**
 * Indica que no existe un empleado con el identificador solicitado.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: excepción de dominio.
 */
public class EmployeeNotFoundException extends RuntimeException {

    /**
     * Crea la excepción para un identificador de empleado inexistente.
     *
     * @param id identificador que no se encontró
     */
    public EmployeeNotFoundException(Long id) {
        super("Employee with id %d was not found".formatted(id));
    }
}
