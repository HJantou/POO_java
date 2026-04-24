package campusconnect.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO CRUD pour les cours. */
public class CoursDAO {

    private final Connection conn;

    public CoursDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public int creer(String code, String intitule, int volumeHoraire,
                     int credit, Integer enseignantId) throws SQLException {
        String sql = "INSERT INTO cours(code,intitule,volume_horaire,credit,enseignant_id) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, code); ps.setString(2, intitule);
            ps.setInt(3, volumeHoraire); ps.setInt(4, credit);
            if (enseignantId != null) ps.setInt(5, enseignantId);
            else ps.setNull(5, Types.INTEGER);
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys();
            return k.next() ? k.getInt(1) : -1;
        }
    }

    public List<CoursRecord> lireTous() throws SQLException {
        String sql = """
            SELECT c.id, c.code, c.intitule, c.volume_horaire, c.credit,
                   c.enseignant_id, u.nom, u.prenom
            FROM cours c
            LEFT JOIN enseignants e ON e.id = c.enseignant_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            ORDER BY c.code
            """;
        List<CoursRecord> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new CoursRecord(
                    rs.getInt("id"), rs.getString("code"),
                    rs.getString("intitule"), rs.getInt("volume_horaire"),
                    rs.getInt("credit"), rs.getInt("enseignant_id"),
                    rs.getString("nom"), rs.getString("prenom")
                ));
            }
        }
        return list;
    }

    public void mettreAJour(int id, String code, String intitule,
                             int vh, int credit, Integer ensId) throws SQLException {
        String sql = "UPDATE cours SET code=?,intitule=?,volume_horaire=?,credit=?,enseignant_id=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code); ps.setString(2, intitule);
            ps.setInt(3, vh); ps.setInt(4, credit);
            if (ensId != null) ps.setInt(5, ensId); else ps.setNull(5, Types.INTEGER);
            ps.setInt(6, id);
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cours WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public record CoursRecord(
        int id, String code, String intitule,
        int volumeHoraire, int credit, int enseignantId,
        String nomEnseignant, String prenomEnseignant
    ) {
        public String getEnseignantNom() {
            return (nomEnseignant != null) ? prenomEnseignant + " " + nomEnseignant : "Non affecte";
        }
    }
}
