package com.udacity.jdnd.course3.critter.pet;

import com.udacity.jdnd.course3.critter.Service.PetService;
import com.udacity.jdnd.course3.critter.entities.Pet;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/pet")
public class PetController {

    private final PetService petServ;

    public PetController(PetService petServ) {
        this.petServ = petServ;
    }

    private PetDTO petToDto(Pet pet) {
        PetDTO dtoPet = new PetDTO();
        dtoPet.setId(pet.getId());
        dtoPet.setType(pet.getType());
        dtoPet.setName(pet.getName());
        dtoPet.setOwnerId(pet.getOwner() != null ? pet.getOwner().getId() : 0L);
        dtoPet.setBirthDate(pet.getBirthDate());
        dtoPet.setNotes(pet.getNotes());
        return dtoPet;
    }

    private Pet dtoToPet(PetDTO dto) {
        Pet pet = new Pet();
        pet.setType(dto.getType());
        pet.setName(dto.getName());
        pet.setBirthDate(dto.getBirthDate());
        pet.setNotes(dto.getNotes());
        return pet;
    }

    @PostMapping
    public PetDTO savePet(@RequestBody PetDTO petDTO) {
        Pet pet = dtoToPet(petDTO);
        Pet saved = petServ.storePet(pet, petDTO.getOwnerId());
        return petToDto(saved);
    }

    @GetMapping("/{petId}")
    public PetDTO getPet(@PathVariable long petId) {
        Pet pet = petServ.findPetById(petId);
        return petToDto(pet);
    }

    @GetMapping
    public List<PetDTO> getPets() {
        return petServ.getAllPets()
                .stream()
                .map(this::petToDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/owner/{ownerId}")
    public List<PetDTO> getPetsByOwner(@PathVariable long ownerId) {
        return petServ.findPetsByCustomerId(ownerId)
                .stream()
                .map(this::petToDto)
                .collect(Collectors.toList());
    }
}
