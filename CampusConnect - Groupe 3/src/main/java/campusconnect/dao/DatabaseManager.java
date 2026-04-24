package campusconnect.dao;

import java.sql.*;

/**
 * Singleton gérant la connexion SQLite et l'initialisation du schéma.
 * Base de données stockée dans le répertoire utilisateur.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:campusconnect.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);
        connection.setAutoCommit(true);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA journal_mode = DELETE");
            st.execute("PRAGMA synchronous = FULL");
        }
        initialiserSchema();
        insererDonneesInitiales();
    }

    public static DatabaseManager getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() { return connection; }

    // ── Schéma complet ────────────────────────────────────────────────────────
    private void initialiserSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // Table utilisateurs (authentification)
            st.execute("""
                CREATE TABLE IF NOT EXISTS utilisateurs (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    login     TEXT    NOT NULL UNIQUE,
                    mdp_hash  TEXT    NOT NULL,
                    role      TEXT    NOT NULL,
                    nom       TEXT    NOT NULL,
                    prenom    TEXT    NOT NULL,
                    email     TEXT    NOT NULL
                )""");

            // Etudiants
            st.execute("""
                CREATE TABLE IF NOT EXISTS etudiants (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    utilisateur_id  INTEGER NOT NULL REFERENCES utilisateurs(id) ON DELETE CASCADE,
                    matricule       TEXT    NOT NULL UNIQUE,
                    annee_etude     INTEGER NOT NULL,
                    filiere         TEXT    NOT NULL
                )""");

            // Enseignants
            st.execute("""
                CREATE TABLE IF NOT EXISTS enseignants (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    utilisateur_id  INTEGER NOT NULL REFERENCES utilisateurs(id) ON DELETE CASCADE,
                    statut          TEXT    NOT NULL,
                    departement     TEXT    NOT NULL
                )""");

            // Cours
            st.execute("""
                CREATE TABLE IF NOT EXISTS cours (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    code            TEXT    NOT NULL UNIQUE,
                    intitule        TEXT    NOT NULL,
                    volume_horaire  INTEGER NOT NULL,
                    credit          INTEGER NOT NULL DEFAULT 0,
                    enseignant_id   INTEGER REFERENCES enseignants(id)
                )""");

            // Groupes
            st.execute("""
                CREATE TABLE IF NOT EXISTS groupes (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom             TEXT    NOT NULL,
                    capacite_max    INTEGER NOT NULL,
                    cours_id        INTEGER NOT NULL REFERENCES cours(id) ON DELETE CASCADE,
                    enseignant_id   INTEGER REFERENCES enseignants(id)
                )""");

            // Salles
            st.execute("""
                CREATE TABLE IF NOT EXISTS salles (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_salle  TEXT    NOT NULL UNIQUE,
                    capacite  INTEGER NOT NULL,
                    type      TEXT    NOT NULL
                )""");

            // Séances
            st.execute("""
                CREATE TABLE IF NOT EXISTS seances (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    groupe_id     INTEGER NOT NULL REFERENCES groupes(id) ON DELETE CASCADE,
                    enseignant_id INTEGER NOT NULL REFERENCES enseignants(id),
                    salle_id      INTEGER NOT NULL REFERENCES salles(id),
                    date_seance   TEXT    NOT NULL,
                    heure_debut   TEXT    NOT NULL,
                    heure_fin     TEXT    NOT NULL
                )""");

            // Inscriptions
            st.execute("""
                CREATE TABLE IF NOT EXISTS inscriptions (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    etudiant_id     INTEGER NOT NULL REFERENCES etudiants(id) ON DELETE CASCADE,
                    groupe_id       INTEGER NOT NULL REFERENCES groupes(id)   ON DELETE CASCADE,
                    date_inscription TEXT   NOT NULL,
                    UNIQUE(etudiant_id, groupe_id)
                )""");

            // Notes
            st.execute("""
                CREATE TABLE IF NOT EXISTS notes (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    inscription_id  INTEGER NOT NULL REFERENCES inscriptions(id) ON DELETE CASCADE,
                    valeur          REAL    NOT NULL,
                    coefficient     INTEGER NOT NULL DEFAULT 1,
                    libelle         TEXT    NOT NULL
                )""");
        }
    }

    // ── Données initiales (admin par défaut) ──────────────────────────────────
    private void insererDonneesInitiales() throws SQLException {
        String check = "SELECT COUNT(*) FROM utilisateurs WHERE role = 'ADMINISTRATEUR'";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(check)) {
            if (rs.getInt(1) == 0) {
                // Mot de passe admin par défaut : "admin123"
                String hash = campusconnect.auth.HashUtil.sha256("admin123");
                try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO utilisateurs(login,mdp_hash,role,nom,prenom,email) VALUES(?,?,?,?,?,?)")) {
                    ps.setString(1, "admin");
                    ps.setString(2, hash);
                    ps.setString(3, "ADMINISTRATEUR");
                    ps.setString(4, "Admin");
                    ps.setString(5, "System");
                    ps.setString(6, "admin@campus.cm");
                    ps.executeUpdate();
                }
            }
        }
    }

    public void fermer() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException e) { e.printStackTrace(); }
    }
}
