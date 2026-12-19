package com.banking.bankingmanagement.service;

import com.banking.bankingmanagement.model.User;
import com.banking.bankingmanagement.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
public class KycService {

    private final String UPLOAD_DIR = "uploads/kyc/";

    @Autowired
    private UserRepository userRepository;

    public String uploadKycDocument(String username, MultipartFile file) {
        log.info("KYC UPLOAD INITIATED: Processing document upload for user '{}', Filename: '{}'", 
                username, file != null ? file.getOriginalFilename() : "null");

        if (file == null || file.isEmpty()) {
            log.warn("KYC UPLOAD FAILED: Empty or null file provided by user '{}'", username);
            throw new RuntimeException("Please select a file to upload.");
        }

        // Fetch user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("KYC UPLOAD FAILED: User not found with username -> '{}'", username);
                    return new RuntimeException("User not found: " + username);
                });

        try {
            // Create directory if it doesn't exist
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                if (created) {
                    log.debug("Created KYC upload directory at path: {}", UPLOAD_DIR);
                }
            }

            // Generate unique filename to prevent overwriting
            String originalFileName = file.getOriginalFilename();
            String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;
            Path filePath = Paths.get(UPLOAD_DIR + uniqueFileName);

            // Save file locally
            Files.write(filePath, file.getBytes());

            // Update user profile with file path
            user.setKycDocumentPath(filePath.toString());
            user.setKycVerified(false); // Pending manual admin review
            userRepository.save(user);

            log.info("KYC UPLOAD SUCCESS: File successfully stored at '{}' for user '{}'", filePath, username);
            return "KYC document uploaded successfully. Pending verification.";

        } catch (IOException e) {
            log.error("KYC UPLOAD ERROR: Failed to write file to disk for user '{}'. Reason: {}", username, e.getMessage(), e);
            throw new RuntimeException("Failed to store KYC document due to a storage error.");
        }
    }
}