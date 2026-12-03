package it.edu.cannizzaro.quartab25.magazzino;

import java.sql.*;

public class MagazzinoDAO {

    /** Pezzi disponibili in magazzino per un dato codice (0 se non c'è). */
    public static int pezziDisponibili(int codice) throws SQLException {
        String sql = "SELECT m.n_pezzi FROM magazzino m JOIN pezzo p ON p.id_pezzo = m.id_pezzo WHERE p.codice = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codice);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("n_pezzi") : 0;
            }
        }
    }

    /** Stampa la giacenza, il guadagno e la spesa di tutti i pezzi. */
    public static void stampaStato() throws SQLException {
        String sql = "SELECT p.codice, p.nome, m.n_pezzi, m.guadagno, m.spesa "
                   + "FROM magazzino m JOIN pezzo p ON p.id_pezzo = m.id_pezzo ORDER BY p.codice";
        double totGuadagno = 0, totSpesa = 0;
        int totPezzi = 0;

        System.out.println(Colors.BLUE + "\n=== STATO MAGAZZINO ===" + Colors.RESET);
        System.out.printf("%-8s %-20s %8s %12s %12s%n", "Codice", "Nome", "Pezzi", "Guadagno", "Spesa");
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("%-8d %-20s %8d %12.2f %12.2f%n",
                        rs.getInt("codice"), rs.getString("nome"), rs.getInt("n_pezzi"),
                        rs.getDouble("guadagno"), rs.getDouble("spesa"));
                totPezzi += rs.getInt("n_pezzi");
                totGuadagno += rs.getDouble("guadagno");
                totSpesa += rs.getDouble("spesa");
            }
        }
        System.out.printf("%-29s %8d %12.2f %12.2f%n%n", "TOTALE", totPezzi, totGuadagno, totSpesa);
    }
}
