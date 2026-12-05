package ma.enset.aspects;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Contexte de sécurité : utilisateurs enregistrés et utilisateur actuellement connecté
public class SecurityContext {
    private static final Map<String, String> passwords = new HashMap<>();
    private static final Map<String, List<String>> roles = new HashMap<>();
    private static String currentUser;

    static {
        addUser("admin", "1234", "ADMIN", "USER");
        addUser("user1", "1234", "USER");
    }

    private SecurityContext() {
    }

    public static void addUser(String username, String password, String... userRoles) {
        passwords.put(username, password);
        roles.put(username, Arrays.asList(userRoles));
    }

    public static void authenticate(String username, String password) {
        if (!password.equals(passwords.get(username))) {
            currentUser = null;
            throw new SecurityException("Authentification échouée pour " + username);
        }
        currentUser = username;
        System.out.println("[Sécurité] " + username + " connecté avec les rôles " + roles.get(username));
    }

    public static void logout() {
        System.out.println("[Sécurité] " + currentUser + " déconnecté");
        currentUser = null;
    }

    public static String getCurrentUser() {
        return currentUser;
    }

    public static boolean hasRole(String role) {
        return currentUser != null && roles.get(currentUser).contains(role);
    }
}