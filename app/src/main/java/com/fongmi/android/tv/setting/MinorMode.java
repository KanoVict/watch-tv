package com.fongmi.android.tv.setting;

import com.github.catvod.utils.Prefers;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class MinorMode {

    public static final String PREFIX = "minor_";
    private static final String KEY_ENABLED = PREFIX + "enabled";
    private static final String KEY_PIN = PREFIX + "pin";

    public static boolean isEnabled() {
        return Prefers.getBoolean(KEY_ENABLED, false);
    }

    public static void enable(String pin) {
        Prefers.put(KEY_PIN, hash(pin));
        Prefers.put(KEY_ENABLED, true);
    }

    public static boolean verify(String pin) {
        String saved = Prefers.getString(KEY_PIN);
        return !saved.isEmpty() && saved.equals(hash(pin));
    }

    public static void disable() {
        Prefers.remove(KEY_ENABLED);
        Prefers.remove(KEY_PIN);
    }

    public static boolean isMinorKey(String key) {
        return key != null && key.startsWith(PREFIX);
    }

    private static String hash(String pin) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
