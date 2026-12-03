package it.edu.cannizzaro.quartab25.magazzino;

import java.sql.*;

public class AcquistoDAO {

    /**
     * Registra un acquisto: salva cittadino, acquirente e acquisto, e aggiorna il magazzino
     * (pezzi, guadagno e spesa). Se qualcosa va storto non viene salvato niente.
     *
     * @return l'id dell'acquirente creato
     */
    public static int registra(Cittadino cittadino, int sconto, int codicePezzo,
                               int pezziComprati, float prezzoFinale) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1) il pezzo
                int idPezzo;
                double prezzoMagazzino;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_pezzo, prezzo_magazzino FROM pezzo WHERE codice = ?")) {
                    ps.setInt(1, codicePezzo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Pezzo non presente nel database.");
                        }
                        idPezzo = rs.getInt("id_pezzo");
                        prezzoMagazzino = rs.getDouble("prezzo_magazzino");
                    }
                }

                // 2) controllo della giacenza (la riga resta bloccata fino al commit)
                int disponibili;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT n_pezzi FROM magazzino WHERE id_pezzo = ? FOR UPDATE")) {
                    ps.setInt(1, idPezzo);
                    try (ResultSet rs = ps.executeQuery()) {
                        disponibili = rs.next() ? rs.getInt("n_pezzi") : 0;
                    }
                }
                if (disponibili < pezziComprati) {
                    throw new IllegalStateException("Pezzi insufficienti in magazzino: disponibili "
                            + disponibili + ", richiesti " + pezziComprati + ".");
                }

                // 3) cittadino
                int idCittadino;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO cittadino (nome, cognome) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, cittadino.getNome());
                    ps.setString(2, cittadino.getCognome());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idCittadino = keys.getInt(1);
                    }
                }

                // 4) acquirente
                int idAcquirente;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO acquirente (id_cittadino, sconto) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idCittadino);
                    ps.setInt(2, sconto);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idAcquirente = keys.getInt(1);
                    }
                }

                // 5) acquisto
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO acquisto (id_acquirente, id_pezzo, pezzi_comprati) VALUES (?, ?, ?)")) {
                    ps.setInt(1, idAcquirente);
                    ps.setInt(2, idPezzo);
                    ps.setInt(3, pezziComprati);
                    ps.executeUpdate();
                }

                // 6) aggiorna il magazzino (stessa logica di Magazzino.aggiornaDopoVendita)
                double spesa = prezzoMagazzino * pezziComprati;
                double incasso = (double) prezzoFinale * pezziComprati;
                double guadagno = Math.round((incasso - spesa) * 100.0) / 100.0;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE magazzino SET n_pezzi = n_pezzi - ?, guadagno = guadagno + ?, "
                      + "spesa = spesa + ? WHERE id_pezzo = ?")) {
                    ps.setInt(1, pezziComprati);
                    ps.setDouble(2, guadagno);
                    ps.setDouble(3, Math.round(spesa * 100.0) / 100.0);
                    ps.setInt(4, idPezzo);
                    ps.executeUpdate();
                }

                conn.commit();
                return idAcquirente;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
