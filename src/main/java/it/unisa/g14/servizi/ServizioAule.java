package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.modello.Aula;
import java.util.List;

/**
 * @brief Gestisce le operazioni sulle aule: inserimento, modifica, cancellazione, ricerca e stato di agibilità.
 * @author Vito Vecchio
 */
public class ServizioAule {

    private final Archivio archivio;
    private final ArchivioFile file;

    /**
     * @brief Costruisce il servizio per la gestione delle aule.
     * @param archivio archivio in memoria dei dati
     * @param file gestore del salvataggio su file
     */
    public ServizioAule(Archivio archivio, ArchivioFile file) {
        this.archivio = archivio;
        this.file = file;
    }

    /**
     * @brief Inserisce una nuova aula e salva su file (FI1.1).
     * @param a l'aula da inserire
     * @throws DatiNonValidiException se un campo è vuoto o il codice esiste già
     */
    public void inserisci(Aula a) throws DatiNonValidiException {
    }

    /**
     * @brief Modifica le informazioni di un'aula esistente.
     * @param a l'aula con i dati aggiornati
     * @throws DatiNonValidiException se i dati inseriti non sono validi
     */
    public void modifica(Aula a) throws DatiNonValidiException {
    }

    /**
     * @brief Cancella un'aula dato il suo codice e rimuove le relative prenotazioni (FI1.3).
     * @param codice il codice univoco dell'aula da eliminare
     */
    public void cancella(String codice) {
    }

    /**
     * @brief Restituisce l'elenco completo delle aule.
     * @return lista di tutte le aule
     */
    public List<Aula> elenco() {
        return null;
    }

    /**
     * @brief Cerca le aule che corrispondono al testo specificato.
     * @param testo criterio di ricerca
     * @return lista delle aule trovate
     */
    public List<Aula> cerca(String testo) {
        return null;
    }

    /**
     * @brief Cerca le aule con capienza almeno pari a quella minima richiesta.
     * @param minima capienza minima richiesta
     * @return lista delle aule idonee
     */
    public List<Aula> cercaPerCapienza(int minima) {
        return null;
    }

    /**
     * @brief Imposta lo stato di agibilità di un'aula.
     * @param codice il codice dell'aula
     * @param agibile true se agibile, false se non agibile
     */
    public void setAgibile(String codice, boolean agibile) {
    }
}