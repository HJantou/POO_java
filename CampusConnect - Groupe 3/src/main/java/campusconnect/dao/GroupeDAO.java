package campusconnect.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO CRUD pour les groupes. */
public class GroupeDAO {

    private final Connection conn;

    public GroupeDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public int creer(String nom, int capaciteMax, int coursId, Integer enseignantId) throws SQLException {
        String sql = "INSERT INTO groupes(nom,capacite_max,cours_id,enseignant_id) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom); ps.setInt(2, capaciteMax); ps.setInt(3, coursId);
            if (enseignantId != null) ps.setInt(4, enseignantId);
            else ps.setNull(4, Types.INTEGER);
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys();
            return k.next() ? k.getInt(1) : -1;
        }
    }

    public List<GroupeRecord> lireTous() throws SQLException {
        String sql = """
            SELECT g.id, g.nom, g.capacite_max, g.cours_id, g.enseignant_id,
                   c.intitule as cours_intitule, c.code as cours_code,
                   u.nom as ens_nom, u.prenom as ens_prenom,
                   (SELECT COUNT(*) FROM inscriptions i WHERE i.groupe_id = g.id) as nb_inscrits
            FROM groupes g
            JOIN cours c ON c.id = g.cours_id
            LEFT JOIN enseignants e ON e.id = g.enseignant_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            ORDER BY c.code, g.nom
            """;
        List<GroupeRecord> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new GroupeRecord(
                    rs.getInt("id"), rs.getString("nom"), rs.getInt("capacite_max"),
                    rs.getInt("cours_id"), rs.getString("cours_intitule"),
                    rs.getString("cours_code"), rs.getInt("enseignant_id"),
                    rs.getString("ens_nom"), rs.getString("ens_prenom"),
                    rs.getInt("nb_inscrits")
                ));
            }
        }
        return list;
    }

    public List<GroupeRecord> lireParEnseignant(int enseignantId) throws SQLException {
        String sql = """
            SELECT g.id, g.nom, g.capacite_max, g.cours_id, g.enseignant_id,
                   c.intitule as cours_intitule, c.code as cours_code,
                   u.nom as ens_nom, u.prenom as ens_prenom,
                   (SELECT COUNT(*) FROM inscriptions i WHERE i.groupe_id = g.id) as nb_inscrits
            FROM groupes g
            JOIN cours c ON c.id = g.cours_id
            LEFT JOIN enseignants e ON e.id = g.enseignant_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE g.enseignant_id = ?
            ORDER BY c.code, g.nom
            """;
        List<GroupeRecord> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new GroupeRecord(
                    rs.getInt("id"), rs.getString("nom"), rs.getInt("capacite_max"),
                    rs.getInt("cours_id"), rs.getString("cours_intitule"),
                    rs.getString("cours_code"), rs.getInt("enseignant_id"),
                    rs.getString("ens_nom"), rs.getString("ens_prenom"),
                    rs.getInt("nb_inscrits")
                ));
            }
        }
        return list;
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM groupes WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public record GroupeRecord(
        int id, String nom, int capaciteMax,
        int coursId, String coursIntitule, String coursCode,
        int enseignantId, String ensNom, String ensPrenom,
        int nbInscrits
    ) {
        public String getEnseignantNom() {
            return ensNom != null ? ensPrenom + " " + ensNom : "Non affecte";
        }
        public boolean estPlein() { return nbInscrits >= capaciteMax; }
    }
}
