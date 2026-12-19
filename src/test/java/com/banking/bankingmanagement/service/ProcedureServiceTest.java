package com.banking.bankingmanagement.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcedureServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private ProcedureService procedureService;

    @Test
    void updateUserRole_Success() {
        int userId = 1;
        String newRole = "ROLE_ADMIN";

        // Mock JdbcTemplate to execute successfully
        when(jdbcTemplate.update(anyString(), eq(userId), eq(newRole))).thenReturn(1);

        // Act & Assert (Should not throw any exception)
        assertDoesNotThrow(() -> procedureService.updateUserRole(userId, newRole));

        verify(jdbcTemplate, times(1)).update(anyString(), eq(userId), eq(newRole));
    }

    @Test
    void updateUserRole_DatabaseError_ThrowsRuntimeException() {
        int userId = 1;
        String newRole = "ROLE_ADMIN";

        // Mock JdbcTemplate to throw a runtime data access exception
        when(jdbcTemplate.update(anyString(), eq(userId), eq(newRole)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> procedureService.updateUserRole(userId, newRole));

        assertTrue(exception.getMessage().contains("Failed to update user role"));
        verify(jdbcTemplate, times(1)).update(anyString(), eq(userId), eq(newRole));
    }
}