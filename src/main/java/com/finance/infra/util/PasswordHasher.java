package com.finance.infra.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class PasswordHasher {
    
    /**
     * Хеширует пароль при помощи SHA-256
     * @param password пароль
     * @return хеш в Base64
     */
    public static String hash(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 адгоритм не доступен", e);
        }
    }

    /**
     * Проверяет совпадает ли пароль с хешем
     * @param password пароль
     * @param hash хеш
     * @return true если совпадают
     */
    public static boolean verify(String passsword, String hash) {
        if (passsword == null || hash == null) {
            return false;
        }
        return hash.equals(hash(passsword));
    }
}
