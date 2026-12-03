package it.edu.cannizzaro.quartab25.magazzino;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        // prova della connessione all'avvio
        try (java.sql.Connection c = Database.getConnection()) {
            System.out.println(Colors.GREEN + "Connesso al database." + Colors.RESET);
        } catch (SQLException e) {
            System.out.println(Colors.RED + "Impossibile connettersi al database: " + e.getMessage() + Colors.RESET);
            return;
        }

        boolean continua = true;
        while (continua) {
            System.out.println(Colors.CYAN + "==============================");
            System.out.println("      GESTIONE MAGAZZINO      ");
            System.out.println("==============================" + Colors.RESET);
            System.out.println("1) Vendita: cerca pezzo per codice");
            System.out.println("2) Vendita: cerca pezzo per marca e modello");
            System.out.println("3) Aggiungi un nuovo pezzo");
            System.out.println("4) Mostra stato del magazzino");
            System.out.println("0) Esci");
            System.out.print(Colors.YELLOW + "Scelta: " + Colors.RESET);

            try {
                int scelta = Integer.parseInt(in.nextLine().trim());
                switch (scelta) {
                    case 0 -> {
                        continua = false;
                        System.out.println(Colors.GREEN + "Uscita dal programma. Ciao!" + Colors.RESET);
                    }
                    case 1, 2 -> vendita(in, scelta);
                    case 3 -> aggiungiPezzo(in);
                    case 4 -> MagazzinoDAO.stampaStato();
                    default -> System.out.println(Colors.RED + "Scelta non valida." + Colors.RESET);
                }
            } catch (SQLException e) {
                System.out.println(Colors.RED + "Errore del database: " + e.getMessage() + Colors.RESET);
            } catch (NumberFormatException e) {
                System.out.println(Colors.RED + "Inserisci un numero valido." + Colors.RESET);
            } catch (RuntimeException e) {
                // i costruttori delle classi lanciano RuntimeException(new Exception("messaggio"))
                String msg = (e.getCause() != null) ? e.getCause().getMessage() : e.getMessage();
                System.out.println(Colors.RED + "Errore: " + msg + Colors.RESET);
            }
        }
    }

    private static void vendita(Scanner in, int scelta) throws SQLException {
        Pezzo trovato;
        if (scelta == 1) {
            System.out.print("Inserisci codice: ");
            int codice = Integer.parseInt(in.nextLine().trim());
            trovato = PezzoDAO.cercaPerCodice(codice);
        } else {
            System.out.print("Inserisci marca: ");
            String marca = in.nextLine().trim();
            System.out.print("Inserisci modello: ");
            String modello = in.nextLine().trim();
            trovato = PezzoDAO.cercaPerMarcaModello(marca, modello);
        }

        if (trovato == null) {
            System.out.println(Colors.RED + "Pezzo non trovato." + Colors.RESET);
            return;
        }

        int disponibili = MagazzinoDAO.pezziDisponibili(trovato.getCodice());
        System.out.println(Colors.GREEN + "\nTrovato: " + trovato.getNome()
                + " | Marca: " + trovato.getMarca()
                + " | Modello: " + trovato.getModello()
                + " | Prezzo base: " + trovato.getPrezzoacquirente()
                + " | Disponibili: " + disponibili
                + Colors.RESET);

        System.out.println(Colors.BLUE + "=== DATI CLIENTE ===" + Colors.RESET);
        System.out.print("Nome: ");
        String nome = in.nextLine().trim();
        System.out.print("Cognome: ");
        String cognome = in.nextLine().trim();
        Cittadino cittadino = new Cittadino(nome, cognome);

        System.out.print("Sconto cliente (%): ");
        int sconto = Integer.parseInt(in.nextLine().trim());
        System.out.print("Quanti pezzi compra? ");
        int n = Integer.parseInt(in.nextLine().trim());

        if (sconto < 1 || sconto > 99) {
            throw new IllegalArgumentException("Lo sconto deve essere tra 1 e 99.");
        }
        if (n < 1) {
            throw new IllegalArgumentException("Devi comprare almeno 1 pezzo.");
        }

        // l'identificativo reale lo genera il database (auto increment)
        Acquirente acq = new Acquirente(
                trovato.getPrezzomagazzino(),
                trovato.getPrezzoacquirente(),
                trovato.getCodice(),
                0,
                sconto,
                n,
                cittadino
        );

        float prezzoSingoloScontato = acq.getPrezzoFinale();
        float totale = prezzoSingoloScontato * n;

        int idAcquirente = AcquistoDAO.registra(cittadino, sconto, trovato.getCodice(), n, prezzoSingoloScontato);

        System.out.println(Colors.CYAN + "\n===== RIEPILOGO ACQUISTO =====" + Colors.RESET);
        System.out.println("Cliente: " + cittadino + " (id " + idAcquirente + ")");
        System.out.println("Pezzo: " + trovato.getNome());
        System.out.println("Prezzo base: " + trovato.getPrezzoacquirente());
        System.out.println("Sconto: " + sconto + "%");
        System.out.println("Prezzo singolo scontato: " + prezzoSingoloScontato);
        System.out.println("Quantità: " + n);
        System.out.println("Totale da pagare: " + totale);
        System.out.println(Colors.GREEN + "Acquisto salvato nel database." + Colors.RESET);

        MagazzinoDAO.stampaStato();
    }

    private static void aggiungiPezzo(Scanner in) throws SQLException {
        System.out.print("Codice: ");
        int codice = Integer.parseInt(in.nextLine().trim());
        System.out.print("Nome: ");
        String nome = in.nextLine().trim();
        System.out.print("Marca: ");
        String marca = in.nextLine().trim();
        System.out.print("Modello: ");
        String modello = in.nextLine().trim();
        System.out.print("Prezzo di acquisto del magazzino: ");
        float prezzoMagazzino = Float.parseFloat(in.nextLine().trim().replace(',', '.'));
        System.out.print("Prezzo di vendita all'acquirente: ");
        float prezzoAcquirente = Float.parseFloat(in.nextLine().trim().replace(',', '.'));
        System.out.print("Quantità in magazzino: ");
        int quantita = Integer.parseInt(in.nextLine().trim());
        if (quantita < 0) {
            throw new IllegalArgumentException("La quantità non può essere negativa.");
        }

        Pezzo p = new Pezzo(prezzoMagazzino, prezzoAcquirente, codice);
        p.setNome(nome);
        p.setMarca(marca);
        p.setModello(modello);

        PezzoDAO.inserisci(p, quantita);
        System.out.println(Colors.GREEN + "Pezzo salvato nel database." + Colors.RESET);
    }
}
