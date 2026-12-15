package com.one.mx.empleados;

import com.one.mx.empleados.entity.Employee;
import com.one.mx.empleados.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Comprueba los endpoints REST de gestión de empleados con el contexto de Spring.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: prueba de integración de la API.
 */
@SpringBootTest(properties = "app.security.api-token=test-employees-api-token")
@AutoConfigureMockMvc
class EmployeesApplicationTests {

    private static final String TEST_API_TOKEN = "test-employees-api-token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void cleanDatabase() {
        employeeRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void supportsSingleEmployeeCrudAndPartialNameSearch() throws Exception {
        String employeeRequest = """
                {
                  "firstName": "Ana",
                  "secondName": "Maria",
                  "paternalLastName": "Lopez",
                  "maternalLastName": "Garcia",
                  "age": 35,
                  "sex": "FEMALE",
                  "dateOfBirth": "15-05-1990",
                  "position": "Analyst"
                }
                """;

        mockMvc.perform(withBearerToken(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].dateOfBirth").value("15-05-1990"))
                .andExpect(jsonPath("$[0].active").value(true))
                .andExpect(jsonPath("$[0].createdAt", not(emptyString())));

        Employee savedEmployee = employeeRepository.findAll().getFirst();
        mockMvc.perform(withBearerToken(get("/employees/{id}", savedEmployee.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana"));

        mockMvc.perform(withBearerToken(get("/employees/search").param("name", "nA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Ana"));

        mockMvc.perform(withBearerToken(put("/employees/{id}", savedEmployee.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"position":"Senior Analyst","active":false}
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Senior Analyst"))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(withBearerToken(delete("/employees/{id}", savedEmployee.getId())))
                .andExpect(status().isNoContent());
        mockMvc.perform(withBearerToken(get("/employees/{id}", savedEmployee.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void rejectsInvalidEmployeeRequest() throws Exception {
        mockMvc.perform(withBearerToken(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{
                                  "firstName":"",
                                  "paternalLastName":"Lopez",
                                  "age":200,
                                  "sex":"FEMALE",
                                  "dateOfBirth":"15-05-1990",
                                  "position":"Analyst"
                                }]
                                """)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void createsMultipleEmployeesInOneRequest() throws Exception {
        String requests = """
                [
                  {
                    "firstName":"Ana",
                    "paternalLastName":"Lopez",
                    "age":35,
                    "sex":"FEMALE",
                    "dateOfBirth":"15-05-1990",
                    "position":"Analyst"
                  },
                  {
                    "firstName":"Luis",
                    "paternalLastName":"Perez",
                    "age":40,
                    "sex":"MALE",
                    "dateOfBirth":"10-01-1985",
                    "position":"Manager"
                  }
                ]
                """;

        mockMvc.perform(withBearerToken(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requests)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void requiresValidBearerTokenForEmployeeEndpoints() throws Exception {
        mockMvc.perform(get("/employees"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/employees").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(withBearerToken(get("/employees")))
                .andExpect(status().isOk());
    }

    @Test
    void requiresCsrfTokenForStateChangingNonApiRequests() throws Exception {
        mockMvc.perform(post("/non-api"))
                .andExpect(status().isForbidden());
    }

    private static MockHttpServletRequestBuilder withBearerToken(
            MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + TEST_API_TOKEN);
    }
}
