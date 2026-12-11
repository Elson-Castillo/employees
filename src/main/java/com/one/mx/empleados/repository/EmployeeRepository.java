package com.one.mx.empleados.repository;

import com.one.mx.empleados.entity.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Proporciona operaciones de persistencia y búsqueda de empleados.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: repositorio.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Obtiene todos los empleados ordenados por identificador ascendente.
     *
     * @return empleados registrados
     */
    List<Employee> findAllByOrderByIdAsc();

    /**
     * Busca coincidencias parciales, ignorando mayúsculas, en los campos de nombre y apellidos.
     *
     * @param firstName        texto a buscar en el primer nombre
     * @param secondName       texto a buscar en el segundo nombre
     * @param paternalLastName texto a buscar en el apellido paterno
     * @param maternalLastName texto a buscar en el apellido materno
     * @return empleados que coinciden con alguno de los campos
     */
    List<Employee> findByFirstNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrPaternalLastNameContainingIgnoreCaseOrMaternalLastNameContainingIgnoreCase(
            String firstName,
            String secondName,
            String paternalLastName,
            String maternalLastName);
}
