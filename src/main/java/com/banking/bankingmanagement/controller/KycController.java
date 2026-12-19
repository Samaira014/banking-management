package com.banking.bankingmanagement.controller;

import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class KycController {

    @Autowired
    private UserRepository userRepository;

    // Define storage directory (e.g., an "uploads" folder in your project root)
    private final String uploadDir = "uploads/kyc/";

    public String uploadKycDocument(String username, MultipartFile file) {
        // 1. Verify user exists
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        if (file.isEmpty()) {
            throw new RuntimeException("Uploaded file is empty. Please select a valid document.");
        }

        try {
            // 2. Create directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 3. Generate a unique file name to prevent overwriting
            String originalFilename = file.getOriginalFilename();
            String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(uniqueFileName);

            // 4. Save file to disk
            Files.copy(file.getInputStream(), filePath);

            // 5. Update user entity with document path and KYC status
            user.setKycDocumentPath(filePath.toString());
            user.setKycVerified(false); // Pending manual admin review
            userRepository.save(user);

            return "KYC document uploaded successfully. Pending verification.";

        } catch (IOException e) {
            // Wrap checked IOException into a RuntimeException so GlobalExceptionHandler catches it as a "FAIL"
            throw new RuntimeException("Failed to store KYC document: " + e.getMessage());
        }
    }
}