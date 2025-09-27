package com.udacity.jdnd.course3.critter.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String phoneNumber;
    private String notes;
    private String name;

    @OneToMany(mappedBy = "owner",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<Pet> pets = new ArrayList<>();

    public Customer() {}

    public long getId() {return id;}

    public void setId(long id){this.id = id;}

    public String getPhoneNumber(){return phoneNumber;}

    public void setPhoneNumber(String phoneNumber){this.phoneNumber=phoneNumber;}

    public String getNotes() {return notes;}

    public void setNotes(String notes) {this.notes = notes;}

    public String getName() {return name;}

    public void setName(String name) {this.name = name;}

    public List<Pet> getPets() {return pets;}

    public void setPets(List<Pet> pets) {this.pets = pets;}

}

