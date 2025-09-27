package com.udacity.jdnd.course3.critter.Service;

import java.util.*;
import java.util.stream.Collectors;

import com.udacity.jdnd.course3.critter.repositories.CustomerRepository;
import com.udacity.jdnd.course3.critter.repositories.EmployeeRepository;
import com.udacity.jdnd.course3.critter.repositories.PetRepository;
import com.udacity.jdnd.course3.critter.repositories.ScheduleRepository;
import com.udacity.jdnd.course3.critter.entities.Employee;
import com.udacity.jdnd.course3.critter.entities.Customer;
import com.udacity.jdnd.course3.critter.entities.Pet;
import com.udacity.jdnd.course3.critter.entities.Schedule;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Transactional
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Save a schedule and link employees & pets.
     * Validates that referenced employees/pets exist.
     */
    public Schedule storeSchedule(Schedule schedule, List<Long> employeeIds, List<Long> pet_Ids) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            throw new IllegalArgumentException("Employee list cannot be empty");
        }
        if (pet_Ids == null || pet_Ids.isEmpty()) {
            throw new IllegalArgumentException("Pet list cannot be empty");
        }
        List<Employee> employees = employeeRepository.findAllById(employeeIds);
        if (employees.size() != new HashSet<>(employeeIds).size()) {
            Set<Long> found = employees.stream().map(Employee::getId).collect(Collectors.toSet());
            List<Long> missing = employeeIds.stream().filter(id -> !found.contains(id)).collect(Collectors.toList());
            throw new IllegalArgumentException("Employee(s) not found: " + missing);
        }
        List<Pet> pets = petRepository.findAllById(pet_Ids);
        if (pets.size() != new HashSet<>(pet_Ids).size()) {
            Set<Long> found = pets.stream().map(Pet::getId).collect(Collectors.toSet());
            List<Long> missing = pet_Ids.stream().filter(id -> !found.contains(id)).collect(Collectors.toList());
            throw new IllegalArgumentException("Pet(s) not found: " + missing);
        }
        schedule.setEmployees(new HashSet<>(employees));
        schedule.setPets(new HashSet<>(pets));
        Schedule saved = scheduleRepository.save(schedule);
        return saved;
    }

    public List<Schedule> findAllSchedules() {
        return scheduleRepository.findAll();
    }

    public List<Schedule> findAllSchedulesForPet(Long pet_Id) {
        Pet pet = petRepository.findById(pet_Id)
                .orElseThrow(() -> new IllegalArgumentException("Pet with id " + pet_Id + " not found"));
        return scheduleRepository.findByPetsContains(pet);
    }

    public List<Schedule> findAllSchedulesForEmployee(long employeeId) {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            return Collections.emptyList();
        }
        Employee employee = employeeOpt.get();
        return scheduleRepository.findByEmployeesContains(employee);
    }

    public List<Schedule> findAllSchedulesForCustomer(long customerId) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return Collections.emptyList();
        }
        Customer customer = customerOpt.get();
        List<Pet> pets = customer.getPets();
        if (pets == null || pets.isEmpty()) return Collections.emptyList();
        return scheduleRepository.findByPetsIn(pets);
    }
}

