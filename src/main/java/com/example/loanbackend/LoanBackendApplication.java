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
     * Ensures legacy NOT NULL columns on users (e.g. email, role) do not block phone-only registration.
     */
    @Bean
    ApplicationRunner makeLegacyUserColumnsNullable(JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                var legacyCols = jdbcTemplate.queryForList(
                        "SELECT COLUMN_NAME, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' " +
                        "AND COLUMN_NAME NOT IN ('id', 'phone', 'password') " +
                        "AND IS_NULLABLE = 'NO' AND COLUMN_DEFAULT IS NULL"
                );
                for (var col : legacyCols) {
                    String colName = String.valueOf(col.get("COLUMN_NAME"));
                    String colType = String.valueOf(col.get("COLUMN_TYPE"));
                    jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN `" + colName + "` " + colType + " NULL DEFAULT NULL");
                    logger.info("Made legacy users.{} ({}) nullable", colName, colType);
                }
            } catch (Exception e) {
                logger.debug("Skipping legacy users column migration: {}", e.getMessage());
            }
        };
    }

}
