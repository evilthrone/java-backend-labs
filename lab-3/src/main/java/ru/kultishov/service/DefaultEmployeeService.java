package ru.kultishov.service;

import org.springframework.stereotype.Service;
import ru.kultishov.exception.EmployeeNotFoundException;
import ru.kultishov.model.Employee;
import ru.kultishov.repository.EmployeeRepository;

import java.util.List;

@Service
public class DefaultEmployeeService implements EmployeeService {
    private final EmployeeRepository repository;

    public DefaultEmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(String name, double salary) {
        return repository.save(new Employee(null, name, salary));
    }

    @Override
    public Employee findById(int id) {
        Employee employee = repository.findById(id);
        if (employee == null) {
            throw new EmployeeNotFoundException("Сотрудник с id=" + id + " не найден");
        }
        return employee;
    }

    @Override
    public Employee findByName(String name) {
        Employee employee = repository.findByName(name);
        if (employee == null) {
            throw new EmployeeNotFoundException("Сотрудник с именем «" + name + "» не найден");
        }
        return employee;
    }

    @Override
    public List<Employee> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(Employee employee) {
        if (!repository.update(employee)) {
            throw new EmployeeNotFoundException("Сотрудник с id=" + employee.id() + " не найден");
        }
    }

    @Override
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}
