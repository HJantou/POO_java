package campusconnect.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO CRUD pour les salles. */
public class SalleDAO {
    private final Connection conn;
    public SalleDAO() throws SQLException { this.conn = DatabaseManager.getInstance().getConnection(); }

    public int creer(String idSalle, int capacite, String type) throws SQLException {
        String sql = "INSERT INTO salles(id_salle,capacite,type) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, idSalle); ps.setInt(2, capacite); ps.setString(3, type);
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys(); return k.next() ? k.getInt(1) : -1;
        }
    }

    public List<SalleRecord> lireTous() throws SQLException {
        List<SalleRecord> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM salles ORDER BY id_salle")) {
            while (rs.next())
                list.add(new SalleRecord(rs.getInt("id"), rs.getString("id_salle"),
                                          rs.getInt("capacite"), rs.getString("type")));
        }
        return list;
    }

    public void mettreAJour(int id, int capacite, String type) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE salles SET capacite=?, type=? WHERE id=?")) {
            ps.setInt(1, capacite); ps.setString(2, type); ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM salles WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public record SalleRecord(int id, String idSalle, int capacite, String type) {}
}
