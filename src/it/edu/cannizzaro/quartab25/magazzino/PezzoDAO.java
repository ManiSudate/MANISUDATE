package it.edu.cannizzaro.quartab25.magazzino;

import java.sql.*;

public class PezzoDAO {

    public static Pezzo cercaPerCodice(int codice) throws SQLException {
        String sql = "SELECT * FROM pezzo WHERE codice = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codice);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? costruisci(rs) : null;
            }
        }
    }

    public static Pezzo cercaPerMarcaModello(String marca, String modello) throws SQLException {
        String sql = "SELECT * FROM pezzo WHERE LOWER(marca) = LOWER(?) AND LOWER(modello) = LOWER(?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, marca);
            ps.setString(2, modello);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? costruisci(rs) : null;
            }
        }
    }

    /** Inserisce il pezzo e crea la sua riga di giacenza nel magazzino. */
    public static void inserisci(Pezzo p, int quantita) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idPezzo;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pezzo (codice, nome, marca, modello, prezzo_magazzino, prezzo_acquirente) "
                      + "VALUES (?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, p.getCodice());
                    ps.setString(2, p.getNome());
                    ps.setString(3, p.getMarca());
                    ps.setString(4, p.getModello());
                    ps.setFloat(5, p.getPrezzomagazzino());
                    ps.setFloat(6, p.getPrezzoacquirente());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idPezzo = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO magazzino (id_pezzo, n_pezzi) VALUES (?, ?)")) {
                    ps.setInt(1, idPezzo);
                    ps.setInt(2, quantita);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static Pezzo costruisci(ResultSet rs) throws SQLException {
        Pezzo p = new Pezzo(rs.getFloat("prezzo_magazzino"),
                            rs.getFloat("prezzo_acquirente"),
                            rs.getInt("codice"));
        p.setNome(rs.getString("nome"));
        p.setMarca(rs.getString("marca"));
        p.setModello(rs.getString("modello"));
        return p;
    }
}
