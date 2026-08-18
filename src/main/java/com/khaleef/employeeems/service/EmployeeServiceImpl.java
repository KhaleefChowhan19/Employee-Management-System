package com.khaleef.employeeems.service;

import com.khaleef.employeeems.exception.DuplicateEmailException;
import com.khaleef.employeeems.exception.ResourceNotFoundException;
import com.khaleef.employeeems.model.Employee;
import com.khaleef.employeeems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implements the employee business logic on top of EmployeeRepository.
 * This is where validation that needs a database lookup happens
 * (e.g. duplicate email checks) — logic too involved for the entity
 * itself but not the controller's job either.
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Employee createEmployee(Employee employee) {
        employeeRepository.findByEmailIgnoreCase(employee.getEmail()).ifPresent(existing -> {
            throw new DuplicateEmailException("An employee with email " + employee.getEmail() + " already exists.");
        });
        return employeeRepository.save(employee);
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No employee found with id " + id));
    }

    @Override
    public List<Employee> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartmentIgnoreCase(department);
    }

    @Override
    public Employee updateEmployee(Long id, Employee updatedData) {
        Employee existing = getEmployeeById(id);

        // If the email is changing, make sure the new one isn't already taken by someone else
        if (!existing.getEmail().equalsIgnoreCase(updatedData.getEmail())) {
            employeeRepository.findByEmailIgnoreCase(updatedData.getEmail()).ifPresent(other -> {
                throw new DuplicateEmailException("An employee with email " + updatedData.getEmail() + " already exists.");
            });
        }

        existing.setFirstName(updatedData.getFirstName());
        existing.setLastName(updatedData.getLastName());
        existing.setEmail(updatedData.getEmail());
        existing.setDepartment(updatedData.getDepartment());
        existing.setSalary(updatedData.getSalary());

        return employeeRepository.save(existing);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee existing = getEmployeeById(id);
        employeeRepository.delete(existing);
    }
}
