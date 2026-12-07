package com.mycompany.mygreeter.backend.core.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

class StatusServiceTest {

    private final DataSource dataSource = mock(DataSource.class);
    private final StatusService service = new StatusService(dataSource);

    @Test
    void backendIsUpWhenTheDatabaseAnswers() throws SQLException {
        var connection = mock(Connection.class);
        when(connection.isValid(5)).thenReturn(true);
        when(dataSource.getConnection()).thenReturn(connection);

        assertThat(service.isUp("backend")).contains(true);
    }

    @Test
    void backendIsDownWhenTheDatabaseDoesNotAnswer() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("down"));

        assertThat(service.isUp("backend")).contains(false);
    }

    @Test
    void unknownSystemIsEmpty() {
        assertThat(service.isUp("unknown")).isEmpty();
    }
}
