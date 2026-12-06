package it.unisa.g14.eccezioni;

/**
 * @brief Eccezione lanciata quando i dati inseriti o modificati non sono validi.
 * @author Vito Vecchio
 */
public class DatiNonValidiException extends Exception {

    /** Versione per la serializzazione Java, richiesta dalle classi Exception. */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo dell'errore.
     * @param messaggio il messaggio da mostrare all'utente
     */
    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}