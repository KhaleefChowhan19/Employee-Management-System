package com.khaleef.employeeems.service;

import com.khaleef.employeeems.model.Employee;

import java.util.List;

public interface EmployeeService {

    Employee createEmployee(Employee employee);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    List<Employee> getEmployeesByDepartment(String department);

    Employee updateEmployee(Long id, Employee updatedData);

    void deleteEmployee(Long id);
}
