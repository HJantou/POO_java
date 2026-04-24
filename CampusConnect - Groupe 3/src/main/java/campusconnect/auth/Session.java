package campusconnect.auth;

/**
 * Gestionnaire de session — pattern Singleton statique.
 * Stocke l'utilisateur connecté et son rôle pendant toute la durée de la session.
 */
public class Session {

    private static String loginConnecte   = null;
    private static String nomConnecte     = null;
    private static String prenomConnecte  = null;
    private static Role   roleConnecte    = null;
    private static int    idConnecte      = -1;

    private Session() {}

    // ── Ouverture de session ──────────────────────────────────────────────────
    public static void ouvrir(int id, String login, String nom,
                               String prenom, Role role) {
        idConnecte     = id;
        loginConnecte  = login;
        nomConnecte    = nom;
        prenomConnecte = prenom;
        roleConnecte   = role;
    }

    // ── Fermeture de session ──────────────────────────────────────────────────
    public static void fermer() {
        idConnecte     = -1;
        loginConnecte  = null;
        nomConnecte    = null;
        prenomConnecte = null;
        roleConnecte   = null;
    }

    // ── Contrôle d'accès ──────────────────────────────────────────────────────
    public static boolean estConnecte()          { return roleConnecte != null; }
    public static boolean estAdmin()             { return roleConnecte == Role.ADMINISTRATEUR; }
    public static boolean estEnseignant()        { return roleConnecte == Role.ENSEIGNANT; }
    public static boolean estEtudiant()          { return roleConnecte == Role.ETUDIANT; }
    public static boolean aRole(Role r)          { return r == roleConnecte; }

    // ── Getters ───────────────────────────────────────────────────────────────
    public static int    getId()          { return idConnecte; }
    public static String getLogin()       { return loginConnecte; }
    public static String getNom()         { return nomConnecte; }
    public static String getPrenom()      { return prenomConnecte; }
    public static Role   getRole()        { return roleConnecte; }
    public static String getNomComplet()  { return prenomConnecte + " " + nomConnecte; }
}
