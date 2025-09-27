package com.udacity.jdnd.course3.critter.Service;
import com.udacity.jdnd.course3.critter.repositories.EmployeeRepository;
import com.udacity.jdnd.course3.critter.entities.Employee;
import com.udacity.jdnd.course3.critter.user.EmployeeSkill;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepo;

    public EmployeeService(EmployeeRepository employeeRepo) {
        this.employeeRepo = employeeRepo;
    }

    public Employee storeEmployee(Employee employee) {
        return employeeRepo.save(employee);
    }

    public Optional<Employee> findById(long employeeId) {
        return employeeRepo.findById(employeeId);
    }

    public Employee findEmployeeById(long employeeId) {
        return employeeRepo.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + employeeId));
    }

    public void updateEmployeeAvailability(Set<DayOfWeek> daysAvailable, Long employeeId) {
        Employee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee with id " + employeeId + " not found"));
        employee.setAvailDay(daysAvailable == null ? new HashSet<>() : new HashSet<>(daysAvailable));
        employeeRepo.save(employee);
    }

    public List<Employee> findEmployeesForService(LocalDate date, Set<EmployeeSkill> requiredSkills) {
        if (date == null || requiredSkills == null || requiredSkills.isEmpty()) {
            throw new IllegalArgumentException("Date and skills must be provided");
        }
        DayOfWeek requestedDay = date.getDayOfWeek();
        List<Employee> availableEmployees = employeeRepo.findByDaysAvailable(requestedDay);
        return availableEmployees.stream()
                .filter(emp -> emp.getSkills() != null && emp.getSkills().containsAll(requiredSkills))
                .collect(Collectors.toList());
    }
}
