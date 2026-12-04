package org.example.vet;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;
import java.util.Map;

public class JpaPetLister {

    public static void main(String[] args) {
        Map<String, String> connection = Map.of(
                "jakarta.persistence.jdbc.url", System.getenv("DB_URL"),
                "jakarta.persistence.jdbc.user", System.getenv("DB_USER"),
                "jakarta.persistence.jdbc.password", System.getenv("DB_PASSWORD"));

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("vetclinic", connection);
             EntityManager em = emf.createEntityManager()) {

            List<Pet> pets = em.createQuery("SELECT p FROM Pet p", Pet.class)
                    .getResultList();

            for (Pet p : pets) {
                System.out.println(p.getId() + ": " + p.getName()
                        + " (" + p.getSpecies() + "), ägare " + p.getOwnerId());
            }
        }
    }
}