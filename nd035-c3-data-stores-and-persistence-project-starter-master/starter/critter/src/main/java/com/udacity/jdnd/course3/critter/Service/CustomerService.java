package com.udacity.jdnd.course3.critter.Service;

import com.udacity.jdnd.course3.critter.repositories.CustomerRepository;
import com.udacity.jdnd.course3.critter.entities.Customer;
import com.udacity.jdnd.course3.critter.entities.Pet;
import com.udacity.jdnd.course3.critter.repositories.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepo;
    private final PetRepository petRepo;

    public CustomerService(CustomerRepository customerRepo, PetRepository petRepo) {
        this.customerRepo = customerRepo;
        this.petRepo = petRepo;
    }

    public List<Customer> findAllCustomers() {
        return customerRepo.findAll();
    }

    public Customer findCustomerByPetId(Long petId){
        Pet pet = petRepo.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet with id " + petId + " not found"));
        Customer owner = pet.getOwner();
        if (owner == null) {
            throw new IllegalArgumentException("Owner not found for pet with id " + petId);
        }
        return owner;
    }

    public Customer storeCustomer(Customer cus, List<Long> pet_Ids) {
        if (pet_Ids != null && !pet_Ids.isEmpty()) {
            List<Pet> pets = petRepo.findAllById(pet_Ids)
                    .stream().toList();
            Set<Long> foundIds = pets.stream()
                    .map(Pet::getId)
                    .collect(Collectors.toSet());
            List<Long> missing = pet_Ids.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            if (!missing.isEmpty()) {
                throw new IllegalArgumentException("Pet(s) not found: " + missing);
            }
            pets.forEach(pet -> pet.setOwner(cus));
            cus.setPets(pets);
        }
        return customerRepo.save(cus);
    }

}

