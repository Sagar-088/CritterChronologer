package com.udacity.jdnd.course3.critter.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import com.udacity.jdnd.course3.critter.repositories.PetRepository;
import com.udacity.jdnd.course3.critter.entities.Pet;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.udacity.jdnd.course3.critter.entities.Customer;
import com.udacity.jdnd.course3.critter.repositories.CustomerRepository;

@Transactional
@Service
public class PetService {

    private static final Logger LOG = Logger.getLogger(PetService.class.getName());

    private final PetRepository petRepo;
    private final CustomerRepository customerRepo;

    public PetService(PetRepository petRepo, CustomerRepository customerRepo) {
        this.petRepo = petRepo;
        this.customerRepo = customerRepo;
    }

    /**
     * Save a pet and link it with the given owner.
     * Throws IllegalArgumentException if owner is not found.
     */
    public Pet storePet(Pet pet, Long ownerId) {
        Optional<Customer> result = customerRepo.findById(ownerId);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("No owner found with id: " + ownerId);
        }
        Customer owner = result.get();
        pet.setOwner(owner);
        Pet persistedPet = petRepo.save(pet);
        if (owner.getPets() == null) {
            owner.setPets(new ArrayList<>());
        }
        if (!owner.getPets().contains(persistedPet)) {
            owner.getPets().add(persistedPet);
            customerRepo.save(owner);
            LOG.fine("Linked pet " + persistedPet.getId() + " with owner " + owner.getId());
        }
        return persistedPet;
    }

    /**
     * Retrieve a pet by id, or fail if not present.
     */
    public Pet findPetById(Long pet_Id) {
        return petRepo.findById(pet_Id)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found for id: " + pet_Id));
    }

    /**
     * Return all pets that belong to a specific customer.
     */
    public List<Pet> findPetsByCustomerId(Long customerId) {
        return petRepo.findByOwnerId(customerId);
    }

    /**
     * Return every pet stored in the system.
     */
    public List<Pet> getAllPets() {
        return petRepo.findAll();
    }
}
