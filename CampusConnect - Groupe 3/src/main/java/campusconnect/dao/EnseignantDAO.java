package campusconnect.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO CRUD pour les enseignants. */
public class EnseignantDAO {

    private final Connection conn;

    public EnseignantDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public int creer(int utilisateurId, String statut, String departement) throws SQLException {
        String sql = "INSERT INTO enseignants(utilisateur_id,statut,departement) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, utilisateurId);
            ps.setString(2, statut);
            ps.setString(3, departement);
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys();
            return k.next() ? k.getInt(1) : -1;
        }
    }

    public List<EnseignantRecord> lireTous() throws SQLException {
        String sql = """
            SELECT e.id, e.statut, e.departement,
                   u.id as uid, u.nom, u.prenom, u.email, u.login
            FROM enseignants e
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            ORDER BY u.nom, u.prenom
            """;
        List<EnseignantRecord> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new EnseignantRecord(
                    rs.getInt("id"), rs.getInt("uid"),
                    rs.getString("statut"), rs.getString("departement"),
                    rs.getString("nom"), rs.getString("prenom"),
                    rs.getString("email"), rs.getString("login")
                ));
            }
        }
        return list;
    }

    public EnseignantRecord lireParUtilisateur(int utilisateurId) throws SQLException {
        String sql = """
            SELECT e.id, e.statut, e.departement,
                   u.id as uid, u.nom, u.prenom, u.email, u.login
            FROM enseignants e
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE u.id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new EnseignantRecord(
                rs.getInt("id"), rs.getInt("uid"),
                rs.getString("statut"), rs.getString("departement"),
                rs.getString("nom"), rs.getString("prenom"),
                rs.getString("email"), rs.getString("login"));
        }
        return null;
    }

    public void mettreAJour(int id, String statut, String dept,
                             String nom, String prenom, String email) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE enseignants SET statut=?, departement=? WHERE id=?")) {
            ps.setString(1, statut); ps.setString(2, dept); ps.setInt(3, id);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE utilisateurs SET nom=?, prenom=?, email=? WHERE id=" +
                "(SELECT utilisateur_id FROM enseignants WHERE id=?)")) {
            ps.setString(1, nom); ps.setString(2, prenom);
            ps.setString(3, email); ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM utilisateurs WHERE id=" +
                "(SELECT utilisateur_id FROM enseignants WHERE id=?)")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public record EnseignantRecord(
        int id, int utilisateurId,
        String statut, String departement,
        String nom, String prenom, String email, String login
    ) {
        public String getNomComplet() { return prenom + " " + nom; }
    }
}
