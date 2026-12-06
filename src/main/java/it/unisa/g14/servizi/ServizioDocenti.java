package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.modello.Docente;
import java.util.List;

/**
 * @brief Gestisce le operazioni sui docenti: inserimento, modifica, cancellazione, elenco e ricerca.
 * @author Vito Vecchio
 */
public class ServizioDocenti {

    private final Archivio archivio;
    private final ArchivioFile file;

    /**
     * @brief Costruisce il servizio per la gestione dei docenti.
     * @param archivio archivio in memoria dei dati
     * @param file gestore del salvataggio su file
     */
    public ServizioDocenti(Archivio archivio, ArchivioFile file) {
        this.archivio = archivio;
        this.file = file;
    }

    /**
     * @brief Inserisce un nuovo docente e salva su file.
     * @param d il docente da inserire
     * @throws DatiNonValidiException se un campo è vuoto o l'email esiste già
     */
    public void inserisci(Docente d) throws DatiNonValidiException {
        // da implementare entro il 14/12
    }

    /**
     * @brief Modifica i dati di un docente esistente.
     * @param d il docente con i dati aggiornati
     * @throws DatiNonValidiException se i dati inseriti non sono validi
     */
    public void modifica(Docente d) throws DatiNonValidiException {
        // da implementare entro il 14/12
    }

    /**
     * @brief Cancella un docente data la sua email.
     * @param email l'email univoca del docente da eliminare
     */
    public void cancella(String email) {
        // da implementare entro il 14/12
    }

    /**
     * @brief Restituisce l'elenco dei docenti ordinato per cognome e poi per nome (FI2.4).
     * @return lista ordinata di tutti i docenti
     */
    public List<Docente> elenco() {
        // da implementare entro il 14/12
        return null;
    }

    /**
     * @brief Cerca i docenti per cognome (anche in parte) o per e-mail intera (A10).
     * @param testo criterio di ricerca (cognome o email)
     * @return lista dei docenti trovati
     */
    public List<Docente> cerca(String testo) {
        // da implementare entro il 14/12
        return null;
    }
}