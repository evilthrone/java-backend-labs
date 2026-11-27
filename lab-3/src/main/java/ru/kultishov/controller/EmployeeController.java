package ru.kultishov.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.kultishov.model.Employee;
import ru.kultishov.service.EmployeeService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Employee> save(@Valid @RequestBody EmployeeRequest request) {
        int id = service.save(request.name(), request.salary());
        Employee employee = new Employee(id, request.name(), request.salary());
        return ResponseEntity.created(URI.create("/employees/" + id)).body(employee);
    }

    @GetMapping("/{id}")
    public Employee findById(@PathVariable("id") int id) {
        return service.findById(id);
    }

    @GetMapping("/by-name")
    public Employee findByName(@RequestParam("name") String name) {
        return service.findByName(name);
    }

    @GetMapping
    public List<Employee> findAll() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("id") int id, @Valid @RequestBody EmployeeRequest request) {
        service.update(new Employee(id, request.name(), request.salary()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") int id) {
        service.deleteById(id);
    }
}
