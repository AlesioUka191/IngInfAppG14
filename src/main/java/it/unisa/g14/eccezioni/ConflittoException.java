package it.unisa.g14.eccezioni;

/**
 * @brief Errore lanciato quando una prenotazione si sovrappone a un'altra (FI3.3, FI3.4, FI3.5).
 *
 * La lancia ServizioPrenotazioni quando l'aula o il docente sono gia' occupati.
 * Il messaggio e' gia' pronto per l'utente: l'interfaccia lo mostra cosi' com'e'.
 * Per una serie ricorrente il messaggio elenca tutte le date in conflitto (FI3.5).
 *
 * E' un'eccezione controllata (extends Exception): chi chiama inserisci,
 * inserisciSerie o cambiaAula e' obbligato dal compilatore a gestirla.
 * @author Alessandro Ruocco
 */
public class ConflittoException extends Exception {

    /** Versione per la serializzazione Java, richiesta dalle classi Exception. */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con il messaggio da mostrare all'utente.
     *
     * @param messaggio descrizione del conflitto, per esempio
     *                  "L'aula A1 e' gia' occupata il 14/12/2026 dalle 09:00 alle 11:00"
     */
    public ConflittoException(String messaggio) {
        super(messaggio);
    }
}
