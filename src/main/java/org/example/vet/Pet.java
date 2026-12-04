package org.example.vet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private Integer id;

    private String name;

    private String species;

    @Column(name = "owner_id")
    private Integer ownerId;

    protected Pet() {
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getSpecies() { return species; }
    public Integer getOwnerId() { return ownerId; }
}