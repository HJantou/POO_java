package campusconnect.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO CRUD pour les étudiants. */
public class EtudiantDAO {

    private final Connection conn;

    public EtudiantDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ── Créer ─────────────────────────────────────────────────────────────────
    public int creer(int utilisateurId, String matricule,
                     int anneeEtude, String filiere) throws SQLException {
        String sql = "INSERT INTO etudiants(utilisateur_id,matricule,annee_etude,filiere) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, utilisateurId);
            ps.setString(2, matricule);
            ps.setInt(3, anneeEtude);
            ps.setString(4, filiere);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    // ── Lire tous ─────────────────────────────────────────────────────────────
    public List<EtudiantRecord> lireTous() throws SQLException {
        String sql = """
            SELECT e.id, e.matricule, e.annee_etude, e.filiere,
                   u.nom, u.prenom, u.email, u.login, u.id as uid
            FROM etudiants e
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            ORDER BY u.nom, u.prenom
            """;
        List<EtudiantRecord> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new EtudiantRecord(
                    rs.getInt("id"), rs.getInt("uid"),
                    rs.getString("matricule"), rs.getInt("annee_etude"),
                    rs.getString("filiere"), rs.getString("nom"),
                    rs.getString("prenom"), rs.getString("email"),
                    rs.getString("login")
                ));
            }
        }
        return list;
    }

    // ── Lire par utilisateur ──────────────────────────────────────────────────
    public EtudiantRecord lireParUtilisateur(int utilisateurId) throws SQLException {
        String sql = """
            SELECT e.id, e.matricule, e.annee_etude, e.filiere,
                   u.nom, u.prenom, u.email, u.login, u.id as uid
            FROM etudiants e
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE u.id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new EtudiantRecord(
                    rs.getInt("id"), rs.getInt("uid"),
                    rs.getString("matricule"), rs.getInt("annee_etude"),
                    rs.getString("filiere"), rs.getString("nom"),
                    rs.getString("prenom"), rs.getString("email"),
                    rs.getString("login")
                );
            }
        }
        return null;
    }

    // ── Mettre à jour ─────────────────────────────────────────────────────────
    public void mettreAJour(int id, int anneeEtude, String filiere,
                             String nom, String prenom, String email) throws SQLException {
        conn.prepareStatement(
            "UPDATE etudiants SET annee_etude=?, filiere=? WHERE id=?")
            .execute();
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE etudiants SET annee_etude=?, filiere=? WHERE id=?")) {
            ps.setInt(1, anneeEtude); ps.setString(2, filiere); ps.setInt(3, id);
            ps.executeUpdate();
        }
        // Mise à jour utilisateur
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE utilisateurs SET nom=?, prenom=?, email=? WHERE id = " +
                "(SELECT utilisateur_id FROM etudiants WHERE id=?)")) {
            ps.setString(1, nom); ps.setString(2, prenom);
            ps.setString(3, email); ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    // ── Supprimer ─────────────────────────────────────────────────────────────
    public void supprimer(int id) throws SQLException {
        // Supprime d'abord l'utilisateur lié (CASCADE supprime l'étudiant)
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM utilisateurs WHERE id = " +
                "(SELECT utilisateur_id FROM etudiants WHERE id=?)")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── Record de données ─────────────────────────────────────────────────────
    public record EtudiantRecord(
        int id, int utilisateurId,
        String matricule, int anneeEtude, String filiere,
        String nom, String prenom, String email, String login
    ) {
        public String getNomComplet() { return prenom + " " + nom; }
    }
}
