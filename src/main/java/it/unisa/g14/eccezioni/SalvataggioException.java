package it.unisa.g14.eccezioni;

/**
 * @brief Eccezione lanciata quando non si riesce a salvare l'archivio su file.
 *
 * Chi la lancia ha già annullato la modifica: i dati in memoria restano
 * come prima e il Gestore può rispovare (FI1.3, FI2.3, IU1.4).
 * @author Alesio Uka
 */
public class SalvataggioException extends Exception {

    /** Versione per la serializzazione Java, rishiesta dalle classi Exceprion */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Costruisce l'eccezione con un messaggio da mostrare all'utente.
     * @param messaggio la descrizione dell'errore
     */
    public SalvataggioException( String messaggio ) {
        super( messaggio );
    }

}
