package com.one.mx.empleados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Inicia la aplicación Spring Boot de gestión de empleados.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: punto de entrada de la aplicación.
 */
//Validar tiempo pipeline
@SpringBootApplication
public class EmployeesApplication {

    /**
     * Inicia el contexto de Spring y ejecuta el servicio.
     *
     * @param args argumentos de inicio de la aplicación
     */
    public static void main(String[] args) {
        SpringApplication.run(EmployeesApplication.class, args);
    }

}
