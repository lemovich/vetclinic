package org.example.vet;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PetFinder {

    record PetRow(int id, String name, String species, int ownerId) {}

    public static List<PetRow> findPetsByName(String name) throws SQLException {
        String sql = "SELECT pet_id, name, species, owner_id FROM pet WHERE name = ?";
        List<PetRow> pets = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(
                System.getenv("DB_URL"),
                System.getenv("DB_USER"),
                System.getenv("DB_PASSWORD"));
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pets.add(new PetRow(
                            rs.getInt("pet_id"),
                            rs.getString("name"),
                            rs.getString("species"),
                            rs.getInt("owner_id")));
                }
            }
        }
        return pets;
    }

    public static void main(String[] args) throws SQLException {
        System.out.println("Sök på 'Rex':");
        System.out.println(findPetsByName("Rex"));

        System.out.println("Sök på injektionsförsöket x' OR '1'='1:");
        System.out.println(findPetsByName("x' OR '1'='1"));
    }
}