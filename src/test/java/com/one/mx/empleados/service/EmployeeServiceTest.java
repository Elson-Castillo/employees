package com.one.mx.empleados.service;

import com.one.mx.empleados.dto.request.EmployeeCreateRequest;
import com.one.mx.empleados.dto.request.EmployeeUpdateRequest;
import com.one.mx.empleados.dto.response.EmployeeResponse;
import com.one.mx.empleados.entity.Employee;
import com.one.mx.empleados.exception.EmployeeNotFoundException;
import com.one.mx.empleados.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifica las operaciones principales de negocio para empleados.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: prueba unitaria de servicio.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createAllDefaultsEmployeeToActiveWhenStatusIsOmitted() {
        EmployeeCreateRequest request = new EmployeeCreateRequest(
                "Ana",
                "Maria",
                "Lopez",
                "Garcia",
                35,
                "FEMALE",
                LocalDate.of(1990, 5, 15),
                "Analyst",
                null);
        when(employeeRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<EmployeeResponse> result = employeeService.createAll(List.of(request));

        assertEquals(1, result.size());
        assertTrue(result.getFirst().active());
        assertEquals("Ana", result.getFirst().firstName());
        verify(employeeRepository).saveAll(anyList());
    }

    @Test
    void updateChangesOnlyProvidedFields() {
        Employee.EmployeeData employeeData = new Employee.EmployeeData()
                .firstName("Ana")
                .secondName("Maria")
                .paternalLastName("Lopez")
                .maternalLastName("Garcia")
                .age(35)
                .sex("FEMALE")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .position("Analyst")
                .active(true);
        Employee employee = new Employee(employeeData);
        EmployeeUpdateRequest request = new EmployeeUpdateRequest(
                null, null, null, null, null, null, null, "Senior Analyst", false);
        when(employeeRepository.findById(7L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        EmployeeResponse result = employeeService.update(7L, request);

        assertEquals("Ana", result.firstName());
        assertEquals("Senior Analyst", result.position());
        assertFalse(result.active());
    }

    @Test
    void findByIdThrowsWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.findById(99L));
    }
}
