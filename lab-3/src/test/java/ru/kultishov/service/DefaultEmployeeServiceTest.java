package ru.kultishov.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kultishov.exception.EmployeeNotFoundException;
import ru.kultishov.model.Employee;
import ru.kultishov.repository.EmployeeRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultEmployeeServiceTest {
    private static final Employee EMPLOYEE = new Employee(42, "Alice", 80_000);

    @Mock
    private EmployeeRepository repository;

    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new DefaultEmployeeService(repository);
    }

    @Test
    void saveReturnsGeneratedId() {
        when(repository.save(new Employee(null, "Alice", 80_000))).thenReturn(42);

        assertEquals(42, service.save("Alice", 80_000));
    }

    @Test
    void findByIdReturnsEmployee() {
        when(repository.findById(42)).thenReturn(EMPLOYEE);

        assertEquals(EMPLOYEE, service.findById(42));
    }

    @Test
    void findByIdThrowsWhenEmployeeDoesNotExist() {
        when(repository.findById(42)).thenReturn(null);

        assertThrows(EmployeeNotFoundException.class, () -> service.findById(42));
    }

    @Test
    void findByNameReturnsEmployee() {
        when(repository.findByName("Alice")).thenReturn(EMPLOYEE);

        assertEquals(EMPLOYEE, service.findByName("Alice"));
    }

    @Test
    void findByNameThrowsWhenEmployeeDoesNotExist() {
        when(repository.findByName("Alice")).thenReturn(null);

        assertThrows(EmployeeNotFoundException.class, () -> service.findByName("Alice"));
    }

    @Test
    void findAllReturnsEmployees() {
        List<Employee> employees = List.of(EMPLOYEE, new Employee(43, "Bob", 60_000));
        when(repository.findAll()).thenReturn(employees);

        assertEquals(employees, service.findAll());
    }

    @Test
    void findAllReturnsEmptyListWhenThereAreNoEmployees() {
        when(repository.findAll()).thenReturn(List.of());

        assertEquals(List.of(), service.findAll());
    }

    @Test
    void updateSucceedsWhenEmployeeExists() {
        when(repository.update(EMPLOYEE)).thenReturn(true);

        assertDoesNotThrow(() -> service.update(EMPLOYEE));
        verify(repository).update(EMPLOYEE);
    }

    @Test
    void updateThrowsWhenEmployeeDoesNotExist() {
        when(repository.update(EMPLOYEE)).thenReturn(false);

        assertThrows(EmployeeNotFoundException.class, () -> service.update(EMPLOYEE));
    }

    @Test
    void deleteByIdPassesIdToRepository() {
        service.deleteById(42);

        verify(repository).deleteById(42);
    }
}
