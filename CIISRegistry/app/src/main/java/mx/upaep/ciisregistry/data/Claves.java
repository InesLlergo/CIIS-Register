package mx.upaep.ciisregistry.data;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Contraseñas: nunca se guardan tal cual, se guarda un hash PBKDF2 con sal.
 * (Solo se usa dentro del paquete data.)
 */
final class Claves {
    private static final int VUELTAS = 12000;

    private Claves() {
    }

    /** Sal aleatoria de 16 bytes en Base64. */
    static String nuevaSal() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    static String hash(String contrasena, String sal) {
        PBEKeySpec spec = new PBEKeySpec(contrasena.toCharArray(), Base64.getDecoder().decode(sal), VUELTAS, 256);
        try {
            byte[] bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(bytes);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash", e);
        } finally {
            spec.clearPassword();
        }
    }

    static boolean coincide(String contrasena, Cuenta cuenta) {
        String h = cuenta.getHash();
        String s = cuenta.getSal();
        if (h == null || s == null) return false;
        return MessageDigest.isEqual(
                hash(contrasena, s).getBytes(StandardCharsets.UTF_8),
                h.getBytes(StandardCharsets.UTF_8));
    }
}
