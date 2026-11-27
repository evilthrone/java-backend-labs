package ru.kultishov.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.kultishov.model.Employee;
import ru.kultishov.repository.EmployeeRepository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class EmployeeControllerTest {
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.hikari.schema", () -> "lab3");
        registry.add("spring.flyway.default-schema", () -> "lab3");
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EmployeeRepository repository;

    @BeforeEach
    void clearEmployees() {
        jdbc.update("DELETE FROM employee");
    }

    @Test
    void postCreatesEmployeeAndReturnsItsLocation() throws Exception {
        String location = mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice","salary":80000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andReturn().getResponse().getHeader("Location");

        assertNotNull(location);
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.salary").value(80_000));
    }

    @Test
    void getByIdReturnsNotFoundForMissingEmployee() throws Exception {
        mvc.perform(get("/employees/{id}", 42))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Сотрудник с id=42 не найден"));
    }

    @Test
    void getByNameReturnsFirstMatchingEmployee() throws Exception {
        int aliceId = repository.save(new Employee(null, "Alice", 80_000));
        repository.save(new Employee(null, "Alice", 90_000));

        mvc.perform(get("/employees/by-name").param("name", "Alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(aliceId));
    }

    @Test
    void getByNameReturnsNotFoundForMissingEmployee() throws Exception {
        mvc.perform(get("/employees/by-name").param("name", "Alice"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllReturnsEmployeesInIdOrder() throws Exception {
        int bobId = repository.save(new Employee(null, "Bob", 50_000));
        int aliceId = repository.save(new Employee(null, "Alice", 80_000));

        mvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(bobId))
                .andExpect(jsonPath("$[1].id").value(aliceId));
    }

    @Test
    void putUpdatesExistingEmployee() throws Exception {
        int id = repository.save(new Employee(null, "Alice", 80_000));

        mvc.perform(put("/employees/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice Smith","salary":95000}
                                """))
                .andExpect(status().isNoContent());

        mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.salary").value(95_000));
    }

    @Test
    void putReturnsNotFoundForMissingEmployee() throws Exception {
        mvc.perform(put("/employees/{id}", 42)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice","salary":80000}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCanBeRepeated() throws Exception {
        int id = repository.save(new Employee(null, "Alice", 80_000));

        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void postRejectsRequestWithoutSalary() throws Exception {
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice"}
                                """))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
