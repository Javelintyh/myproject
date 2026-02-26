package com.gdou.suyuan1.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

public class SourceCodeGenerator {
    public static String generateSourceId(String prefix) {
        String seed = prefix + "-" + UUID.randomUUID();
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(seed.getBytes(StandardCharsets.UTF_8));
            String b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
            return b64.substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            return UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16);
        }
    }

    public static String buildQrPayload(String sourceId) {
        return "suyuan://trace?sid=" + sourceId;
    }
}













