package com.one.mx.empleados.service;

import com.one.mx.empleados.dto.request.EmployeeCreateRequest;
import com.one.mx.empleados.dto.request.EmployeeUpdateRequest;
import com.one.mx.empleados.dto.response.EmployeeResponse;
import com.one.mx.empleados.entity.Employee;
import com.one.mx.empleados.exception.EmployeeNotFoundException;
import com.one.mx.empleados.repository.EmployeeRepository;
import java.util.List;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementa las operaciones de negocio para administrar empleados.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: servicio.
 */
@Service
@Transactional
public class EmployeeService {

    private static final boolean DEFAULT_ACTIVE_STATUS = true;

    private final EmployeeRepository employeeRepository;

    /**
     * Crea el servicio con el repositorio que utiliza para acceder a los empleados.
     *
     * @param employeeRepository repositorio de persistencia de empleados
     */
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Obtiene todos los empleados.
     *
     * @return empleados registrados como respuestas de API
     */
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAllByOrderByIdAsc().stream()
                .map(EmployeeService::toResponse)
                .toList();
    }

    /**
     * Busca un empleado por su identificador.
     *
     * @param id identificador del empleado
     * @return datos del empleado encontrado
     * @throws EmployeeNotFoundException si no existe el empleado solicitado
     */
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    /**
     * Registra uno o varios empleados.
     *
     * @param requests datos de los empleados a crear
     * @return empleados creados
     */
    public List<EmployeeResponse> createAll(List<EmployeeCreateRequest> requests) {
        List<Employee> employees = requests.stream()
                .map(EmployeeService::toEntity)
                .toList();
        return employeeRepository.saveAll(employees).stream()
                .map(EmployeeService::toResponse)
                .toList();
    }

    /**
     * Actualiza los campos proporcionados de un empleado.
     *
     * @param id      identificador del empleado a actualizar
     * @param request valores que se desean modificar
     * @return empleado actualizado
     * @throws EmployeeNotFoundException si no existe el empleado solicitado
     */
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = findEntityById(id);
        updateIfPresent(request.firstName(), employee::setFirstName);
        updateIfPresent(request.secondName(), employee::setSecondName);
        updateIfPresent(request.paternalLastName(), employee::setPaternalLastName);
        updateIfPresent(request.maternalLastName(), employee::setMaternalLastName);
        updateIfPresent(request.age(), employee::setAge);
        updateIfPresent(request.sex(), employee::setSex);
        updateIfPresent(request.dateOfBirth(), employee::setDateOfBirth);
        updateIfPresent(request.position(), employee::setPosition);
        if (request.active() != null) {
            employee.setActive(request.active());
        }
        return toResponse(employeeRepository.save(employee));
    }

    /**
     * Elimina un empleado existente.
     *
     * @param id identificador del empleado a eliminar
     * @throws EmployeeNotFoundException si no existe el empleado solicitado
     */
    public void delete(Long id) {
        Employee employee = findEntityById(id);
        employeeRepository.delete(employee);
    }

    /**
     * Busca coincidencias parciales en nombres y apellidos.
     *
     * @param name texto que se buscará sin distinguir mayúsculas
     * @return empleados que coinciden
     */
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByName(String name) {
        return employeeRepository
                .findByFirstNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrPaternalLastNameContainingIgnoreCaseOrMaternalLastNameContainingIgnoreCase(
                        name, name, name, name)
                .stream()
                .map(EmployeeService::toResponse)
                .toList();
    }

    /**
     * Recupera la entidad de empleado requerida por las operaciones del servicio.
     *
     * @param id identificador del empleado
     * @return entidad encontrada
     * @throws EmployeeNotFoundException si no existe un empleado con el identificador indicado
     */
    private Employee findEntityById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    /**
     * Convierte los datos de creación en una entidad lista para persistirse.
     *
     * @param request datos recibidos para crear el empleado
     * @return entidad de empleado con los campos de la solicitud y el estado activo predeterminado
     */
    private static Employee toEntity(EmployeeCreateRequest request) {
        Employee.EmployeeData data = new Employee.EmployeeData()
                .firstName(request.firstName())
                .secondName(request.secondName())
                .paternalLastName(request.paternalLastName())
                .maternalLastName(request.maternalLastName())
                .age(request.age())
                .sex(request.sex())
                .dateOfBirth(request.dateOfBirth())
                .position(request.position())
                .active(request.active() == null ? DEFAULT_ACTIVE_STATUS : request.active());
        return new Employee(data);
    }

    /**
     * Convierte una entidad persistida en el DTO de respuesta de la API.
     *
     * @param employee entidad de empleado que se expondrá
     * @return representación de respuesta del empleado
     */
    private static EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getSecondName(),
                employee.getPaternalLastName(),
                employee.getMaternalLastName(),
                employee.getAge(),
                employee.getSex(),
                employee.getDateOfBirth(),
                employee.getPosition(),
                employee.getCreatedAt(),
                employee.isActive());
    }

    /**
     * Aplica una actualización únicamente cuando el valor proporcionado no es nulo.
     *
     * @param value valor opcional que se aplicará
     * @param updater acción que actualiza el campo correspondiente
     * @param <T> tipo del valor y del campo actualizado
     */
    private static <T> void updateIfPresent(T value, Consumer<T> updater) {
        if (value != null) {
            updater.accept(value);
        }
    }
}
