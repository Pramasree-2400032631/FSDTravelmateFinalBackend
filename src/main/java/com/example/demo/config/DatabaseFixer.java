package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseFixer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseFixer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            // Force MySQL to accept massive Base64 strings for images instead of truncating at 255 chars
            jdbcTemplate.execute("ALTER TABLE homestay_images MODIFY image_url LONGTEXT");
            System.out.println("DATABASE FIXER: Successfully altered homestay_images column to LONGTEXT.");
        } catch (Exception e) {
            // Table might not exist yet or no permission, which is fine
        }
    }
}
