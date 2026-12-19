package com.banking.bankingmanagement.controller;

import com.banking.bankingmanagement.dto.ApiResponse;
import com.banking.bankingmanagement.service.ProcedureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ProcedureService procedureService;

    // Endpoint that triggers the database stored procedure
    @PostMapping("/update-user-role")
    public ResponseEntity<ApiResponse<Void>> updateRole(@RequestParam int userId, @RequestParam String newRole) {
        
        // Call the stored procedure logic
        procedureService.updateUserRole(userId, newRole);
        
        return ResponseEntity.ok(
            ApiResponse.success("Stored procedure executed successfully! Role updated to " + newRole + " for User ID: " + userId)
        );
    }
}