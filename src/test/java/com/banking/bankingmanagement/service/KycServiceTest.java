package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KycServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private KycService kycService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setUsername("samaira");
        mockUser.setEmail("samaira@gmail.com");
    }

    @Test
    void uploadKycDocument_Success() {
        MockMultipartFile file = new MockMultipartFile(
                "file", 
                "aadhaar.pdf", 
                "application/pdf", 
                "mock-pdf-content".getBytes()
        );

        when(userRepository.findByUsername("samaira")).thenReturn(Optional.of(mockUser));
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        String result = kycService.uploadKycDocument("samaira", file);

        assertNotNull(result);
        assertTrue(result.contains("KYC document uploaded successfully"));
        assertFalse(mockUser.isKycVerified()); // Pending manual review flag
        verify(userRepository, times(1)).save(mockUser);
    }

    @Test
    void uploadKycDocument_EmptyFile_ThrowsException() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", 
                "empty.pdf", 
                "application/pdf", 
                new byte[0]
        );

        assertThrows(RuntimeException.class, () -> kycService.uploadKycDocument("samaira", emptyFile));
        verify(userRepository, never()).findByUsername(anyString());
    }

    @Test
    void uploadKycDocument_UserNotFound_ThrowsException() {
        MockMultipartFile file = new MockMultipartFile(
                "file", 
                "aadhaar.pdf", 
                "application/pdf", 
                "mock-pdf-content".getBytes()
        );

        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> kycService.uploadKycDocument("unknown", file));
        verify(userRepository, never()).save(any(User.class));
    }
}