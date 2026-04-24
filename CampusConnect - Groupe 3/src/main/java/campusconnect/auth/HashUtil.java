package campusconnect.auth;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Utilitaire de hachage SHA-256 pour les mots de passe. */
public class HashUtil {

    private HashUtil() {}

    /**
     * Retourne le hash SHA-256 hexadécimal d'une chaîne.
     * @param input texte en clair
     * @return hash hex 64 caractères
     */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 indisponible", e);
        }
    }

    /** Vérifie qu'un mot de passe en clair correspond à un hash stocké. */
    public static boolean verifier(String mdpClair, String hashStocke) {
        return sha256(mdpClair).equals(hashStocke);
    }
}
