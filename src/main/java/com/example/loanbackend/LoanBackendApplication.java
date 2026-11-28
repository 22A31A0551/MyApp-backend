package com.example.loanbackend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LoanBackendApplication {

    private static final Logger logger = LoggerFactory.getLogger(LoanBackendApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(LoanBackendApplication.class, args);
    }

    /**
     * Ensures legacy NOT NULL constraint on users.email does not block phone-only registration.
     */
    @Bean
    ApplicationRunner makeLegacyUserEmailNullable(JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN email VARCHAR(255) NULL DEFAULT NULL");
                logger.info("Verified legacy users.email column is nullable");
            } catch (Exception e) {
                logger.debug("Skipping users.email column migration: {}", e.getMessage());
            }
        };
    }

}
