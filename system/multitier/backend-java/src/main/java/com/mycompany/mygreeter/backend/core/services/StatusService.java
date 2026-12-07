package com.mycompany.mygreeter.backend.core.services;

import java.util.Optional;
import javax.sql.DataSource;

import org.springframework.stereotype.Service;

// Answers "is this part of the system up?" for the frontend's wake-up screen. Any failure is DOWN,
// never an exception.
@Service
public class StatusService {

    private static final int DB_VALID_TIMEOUT_SECONDS = 5;

    private final DataSource dataSource;

    public StatusService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Empty for an unknown system; otherwise whether it is up. */
    public Optional<Boolean> isUp(String system) {
        return switch (system) {
            case "backend" -> Optional.of(databaseAnswers());
            default -> Optional.empty();
        };
    }

    private boolean databaseAnswers() {
        try (var connection = dataSource.getConnection()) {
            return connection.isValid(DB_VALID_TIMEOUT_SECONDS);
        } catch (Exception e) {
            return false;
        }
    }
}
