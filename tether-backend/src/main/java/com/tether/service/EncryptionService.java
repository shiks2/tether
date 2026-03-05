package com.tether.service;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class EncryptionService {

    private static final String ALGORITHM = "AES";

    // In production, this key should be managed by a Key Management Service (KMS) or Vault.
    // For MVP, we will generate one or use a fixed one for testing. 
    // To allow the client to decrypt, we might need a shared secret strategy.
    // Requirement says: "Prepare the ground for AES-256... logic later". 
    // Phase 2 Plan says: "Encrypt on Upload".
    
    // Let's use a simple fixed key for MVP demo purposes so we can verify easily.
    // 32 bytes for AES-256
    private static final String TEST_KEY = "12345678901234567890123456789012"; 

    public String encrypt(String data) throws Exception {
        SecretKey key = new SecretKeySpec(TEST_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public String decrypt(String encryptedData) throws Exception {
        SecretKey key = new SecretKeySpec(TEST_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
