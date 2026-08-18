package com.khaleef.employeeems.repository;

import com.khaleef.employeeems.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Employee.
 *
 * Extending JpaRepository gives us save(), findById(), findAll(),
 * deleteById(), etc. for free — no SQL or implementation code needed.
 * The two methods below are "derived queries": Spring Data JPA
 * generates the SQL from the method name itself at startup.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartmentIgnoreCase(String department);

    Optional<Employee> findByEmailIgnoreCase(String email);
}
