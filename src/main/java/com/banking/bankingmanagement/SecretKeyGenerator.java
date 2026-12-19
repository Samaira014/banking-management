package com.banking.bankingmanagement;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Base64;

public class SecretKeyGenerator {
    public static void main(String[] args) {
        // HS512 ke liye secure secret key generate karna
        SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        
        // Base64 format mein convert karna taaki application.properties mein rakh sakein
        String secretString = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        
        System.out.println("Generated Secret Key: " + secretString);
    }
}