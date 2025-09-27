package com.udacity.jdnd.course3.critter.user;

import com.udacity.jdnd.course3.critter.Service.CustomerService;
import com.udacity.jdnd.course3.critter.Service.EmployeeService;
import com.udacity.jdnd.course3.critter.entities.Customer;
import com.udacity.jdnd.course3.critter.entities.Employee;
import org.springframework.web.bind.annotation.*;
import com.udacity.jdnd.course3.critter.entities.Pet;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles web requests related to Users.
 *
 * Includes requests for both customers and employees. Splitting this into separate user and customer controllers
 * would be fine too.
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final CustomerService customerService;
    private final EmployeeService employeeService;

    public UserController(CustomerService customerService, EmployeeService employeeService) {
        this.customerService = customerService;
        this.employeeService = employeeService;
    }
    private CustomerDTO toCustomerDTO(Customer cus){
        CustomerDTO cusDTO = new CustomerDTO();
        cusDTO.setId(cus.getId());
        cusDTO.setName(cus.getName());
        cusDTO.setNotes(cus.getNotes());
        cusDTO.setPhoneNumber(cus.getPhoneNumber());
        List<Long> p_Ids = (cus.getPets() == null)
                ? java.util.Collections.emptyList()
                : cus.getPets().stream().map(Pet::getId).collect(Collectors.toList());
        cusDTO.setPetIds(p_Ids);
        return cusDTO;
    }

    private EmployeeDTO toEmployeeDTO(Employee emp) {
        EmployeeDTO empDTO = new EmployeeDTO();
        empDTO.setDaysAvailable(emp.getAvailDay() == null ? null : emp.getAvailDay());
        empDTO.setId(emp.getId());
        empDTO.setName(emp.getName());
        empDTO.setSkills(emp.getSkills() == null ? java.util.Collections.emptySet() : emp.getSkills());
        return empDTO;
    }

    @PostMapping("/customer")
    public CustomerDTO saveCustomer(@RequestBody CustomerDTO cusDTO){
        Customer cus = new Customer();
        cus.setName(cusDTO.getName());
        cus.setPhoneNumber(cusDTO.getPhoneNumber());
        cus.setNotes(cusDTO.getNotes());
        List<Long> p_Id = cusDTO.getPetIds();
        Customer saved = customerService.storeCustomer(cus, p_Id);
        return toCustomerDTO(saved);
    }

    @GetMapping("/customer")
    public List<CustomerDTO> getAllCustomers(){
        return customerService.findAllCustomers().stream()
                .map(this::toCustomerDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/customer/pet/{petId}")
    public CustomerDTO getOwnerByPet(@PathVariable long petId){
        Customer owner = customerService.findCustomerByPetId(petId);
        return toCustomerDTO(owner);
    }


    @PostMapping("/employee")
    public EmployeeDTO saveEmployee(@RequestBody EmployeeDTO empDTO) {
        Employee emp = new Employee();
        emp.setName(empDTO.getName());
        emp.setAvailDay(empDTO.getDaysAvailable());
        emp.setSkills(empDTO.getSkills());
        Employee saved = employeeService.storeEmployee(emp);
        return toEmployeeDTO(saved);
    }

    /**
     * Note: some starter versions use POST for this route. Tests expect GET to fetch an emp by id.
     */
    @GetMapping("/employee/{employeeId}")
    public EmployeeDTO getEmployee(@PathVariable long employeeId) {
        Employee emp = employeeService.findEmployeeById(employeeId);
        return toEmployeeDTO(emp);
    }

    @PutMapping("/employee/{employeeId}")
    public void setAvailability(@RequestBody Set<DayOfWeek> daysAvailable, @PathVariable long employeeId) {
        employeeService.updateEmployeeAvailability(daysAvailable, employeeId);
    }

    /**
     * Finds employees for a service request.
     * Tests expect a POST endpoint that accepts an EmployeeRequestDTO in the body.
     */
    @GetMapping("/employee/availability")
    public List<EmployeeDTO> findEmployeesForService(@RequestBody EmployeeRequestDTO empDTO) {
        List<Employee> emp = employeeService.findEmployeesForService(empDTO.getDate(), empDTO.getSkills());
        return emp.stream().map(this::toEmployeeDTO).collect(Collectors.toList());
    }

}
