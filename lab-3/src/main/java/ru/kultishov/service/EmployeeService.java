package ru.kultishov.service;

import ru.kultishov.model.Employee;

import java.util.List;

public interface EmployeeService {
    int save(String name, double salary);

    Employee findById(int id);

    Employee findByName(String name);

    List<Employee> findAll();

    void update(Employee employee);

    void deleteById(int id);
}
