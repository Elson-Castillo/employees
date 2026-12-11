package com.one.mx.empleados.controller;

import com.one.mx.empleados.dto.request.EmployeeCreateRequest;
import com.one.mx.empleados.dto.request.EmployeeUpdateRequest;
import com.one.mx.empleados.dto.response.EmployeeResponse;
import com.one.mx.empleados.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone los endpoints REST para consultar y administrar empleados.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: controlador REST.
 */
@RestController
@RequestMapping("/employees")
@Validated
@Tag(name = "Employees", description = "Operaciones para consultar y administrar empleados")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Obtiene todos los empleados registrados.
     *
     * @return lista de empleados; puede estar vacía si no hay registros
     */
    @Operation(
            summary = "Listar empleados",
            description = "Devuelve todos los empleados registrados, ordenados por identificador.",
            operationId = "findAllEmployees")
    @ApiResponse(responseCode = "200", description = "Lista de empleados obtenida correctamente")
    @GetMapping
    public List<EmployeeResponse> findAll() {
        return employeeService.findAll();
    }

    /**
     * Recupera los datos de un empleado por su identificador.
     *
     * @param id identificador del empleado
     * @return información del empleado encontrado
     */
    @Operation(
            summary = "Obtener empleado",
            description = "Busca y devuelve el detalle de un empleado por su identificador.",
            operationId = "findEmployeeById")
    @GetMapping("/{id}")
    public EmployeeResponse findById(
            @Parameter(description = "Identificador del empleado", example = "1")
            @PathVariable Long id) {
        return employeeService.findById(id);
    }

    /**
     * Registra uno o varios empleados en una sola solicitud.
     *
     * @param requests datos de los empleados que se van a registrar
     * @return empleados creados y la ubicación del primer recurso creado
     */
    @Operation(
            summary = "Crear empleados",
            description = "Registra uno o varios empleados. Si se omite active, su valor predeterminado es true.",
            operationId = "createEmployees")
    @PostMapping
    public ResponseEntity<List<EmployeeResponse>> create(
            @RequestBody @NotEmpty List<@Valid EmployeeCreateRequest> requests) {
        List<EmployeeResponse> createdEmployees = employeeService.createAll(requests);
        URI location = URI.create("/employees/" + createdEmployees.getFirst().id());
        return ResponseEntity.created(location).body(createdEmployees);
    }

    /**
     * Actualiza únicamente los campos proporcionados para un empleado.
     *
     * @param id      identificador del empleado que se actualizará
     * @param request campos que se desean modificar
     * @return empleado con los datos actualizados
     */
    @Operation(
            summary = "Actualizar empleado",
            description = "Actualiza parcialmente un empleado; los campos omitidos conservan su valor actual.",
            operationId = "updateEmployee")
    @PutMapping("/{id}")
    public EmployeeResponse update(
            @Parameter(description = "Identificador del empleado", example = "1")
            @PathVariable Long id,
            @RequestBody @Valid EmployeeUpdateRequest request) {
        return employeeService.update(id, request);
    }

    /**
     * Elimina un empleado por su identificador.
     *
     * @param id identificador del empleado que se eliminará
     * @return respuesta sin contenido cuando la eliminación es correcta
     */
    @Operation(
            summary = "Eliminar empleado",
            description = "Elimina el empleado indicado por su identificador.",
            operationId = "deleteEmployee")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del empleado", example = "1")
            @PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Busca empleados cuyo nombre o apellido contenga el texto indicado.
     *
     * @param name texto parcial que se buscará, sin distinguir mayúsculas de minúsculas
     * @return empleados que coinciden con el texto de búsqueda
     */
    @Operation(
            summary = "Buscar empleados por nombre",
            description = "Busca coincidencias parciales, sin distinguir mayúsculas, en nombres y apellidos.",
            operationId = "searchEmployeesByName")
    @GetMapping("/search")
    public List<EmployeeResponse> search(
            @Parameter(description = "Texto parcial a buscar en nombres y apellidos", example = "Ana", required = true)
            @RequestParam @NotBlank String name) {
        return employeeService.searchByName(name.trim());
    }
}
