package fr.easy2drive.gestion.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    /** Hash produit par PHP password_hash('rasmuslerdorf', PASSWORD_DEFAULT) (exemple de la doc php.net). */
    private static final String HASH_PHP = "$2y$10$.vGA1O9wmRjrwAVXD98HNOgsNpDczlqm3Jq7KnEd1rVAGv3Fykk1a";

    @Test
    void verifieUnHashProduitParPhp() {
        assertTrue(PasswordUtil.verifier("rasmuslerdorf", HASH_PHP));
        assertFalse(PasswordUtil.verifier("mauvais", HASH_PHP));
    }

    /** Hash du jeu d'essai devdb (DOC-SLAM/SQL/devdb/v0/jeu_essaie_v0.sql) : mot de passe « Test1234! ». */
    @Test
    void verifieLeHashDuJeuDEssai() {
        String hash = "$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2";
        assertTrue(PasswordUtil.verifier("Test1234!", hash));
        assertFalse(PasswordUtil.verifier("test1234!", hash));
    }

    @Test
    void refuseLesHashInvalidesSansException() {
        assertFalse(PasswordUtil.verifier("directeur", "directeur")); // mot de passe en clair
        assertFalse(PasswordUtil.verifier("x", null));
        assertFalse(PasswordUtil.verifier("x", "$2y$10$tropcourt"));
    }

    @Test
    void hacherProduitUnHash2yVerifiable() {
        String h = PasswordUtil.hacher("Secret#2026abc");
        assertTrue(h.startsWith("$2y$10$"));
        assertEquals(60, h.length());
        assertTrue(PasswordUtil.verifier("Secret#2026abc", h));
    }

    @Test
    void complexiteIdentiqueAuPhp() {
        assertTrue(PasswordUtil.respecteComplexite("Abcdefgh123!"));
        assertFalse(PasswordUtil.respecteComplexite("Abcdefg123!"));   // 11 caractères
        assertFalse(PasswordUtil.respecteComplexite("abcdefgh123!"));  // pas de majuscule
        assertFalse(PasswordUtil.respecteComplexite("ABCDEFGH123!"));  // pas de minuscule
        assertFalse(PasswordUtil.respecteComplexite("Abcdefghijk!"));  // pas de chiffre
        assertFalse(PasswordUtil.respecteComplexite("Abcdefgh1234"));  // pas de spécial
        assertFalse(PasswordUtil.respecteComplexite(null));
    }

    @Test
    void deuxHashDuMemeMotDePasseSontDifferents() {
        // sel aléatoire : le même mot de passe ne donne jamais deux fois le même hash
        assertNotEquals(PasswordUtil.hacher("Secret#2026abc"), PasswordUtil.hacher("Secret#2026abc"));
    }

    @Test
    void libelleDeForceCommeLaJaugeDuPhp() {
        assertEquals("", PasswordUtil.libelleForce(""));
        assertEquals("", PasswordUtil.libelleForce(null));
        assertEquals("Très faible", PasswordUtil.libelleForce("abc"));        // minuscule
        assertEquals("Faible", PasswordUtil.libelleForce("abcD"));            // + majuscule
        assertEquals("Moyen", PasswordUtil.libelleForce("abcD1"));            // + chiffre
        assertEquals("Fort", PasswordUtil.libelleForce("abcD1!"));            // + spécial
        assertEquals("Très fort", PasswordUtil.libelleForce("abcdefgD1234!")); // + 12 caractères
    }
}
