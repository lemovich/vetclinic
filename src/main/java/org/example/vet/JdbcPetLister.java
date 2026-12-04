package org.example.vet;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcPetLister {

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT pet_id, name, species, owner_id FROM pet";
        System.out.println("SQL: " + sql);

        try (Connection conn = DriverManager.getConnection(
                System.getenv("DB_URL"),
                System.getenv("DB_USER"),
                System.getenv("DB_PASSWORD"));
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(rs.getInt("pet_id") + ": "
                        + rs.getString("name") + " ("
                        + rs.getString("species") + "), ägare "
                        + rs.getInt("owner_id"));
            }
        }
    }
}