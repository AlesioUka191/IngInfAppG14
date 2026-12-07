package it.unisa.g14.archivio;

import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Le tre liste dei dati in memoria: aule, docenti e prenotazioni.
 *
 * È l'unica fonte dei dati del programma: i servizi leggono e modificano
 * queste liste, ArchivioFile le salva e le carica dal file JSON.
 * @author Alesio Uka
 */
public class Archivio {
    /** Tutte le aule inserite */
    private List<Aula> aule;

    /** Tutti i docenti inseriti */
    private List<Docente> docenti;

    /** Tutte le prenotazioni, singole e della serie */
    private List<Prenotazione> prenotazioni;

    /**
     * @brief Crea un archivio vuoto, senza aule, docenti né prenotazioni.
     *
     * Serve anche a Jackson per ricreare l'archivio quando legge il file.
     */
    public Archivio(){
        aule = new ArrayList<>();
        docenti = new ArrayList<>();
        prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce la lista dei docenti.
     * @return la lista dei docenti, modificabile dai servizi
     */
    public List<Docente> getDocenti() { return docenti; }

    /**
     * @brief Restituisce la lista delle aule
     * @return la lista delle aule, modificabile dai servizi
     */
    public List<Aula> getAule() { return aule; }

    /**
     * @brief Restituisce la lista delle prenotazioni.
     * @return la lista delle prenotazioni, modificabile dai servizi
     */
    public List<Prenotazione> getPrenotazioni() { return prenotazioni; }

    /**
     * @brief Cerca un'aula per codice, senza distinguere maiuscole e minuscole (A10).
     * @param codice il codice dell'aula, per esempio "A1"
     * @return l'aula trovata, oppure null se non esiste o se il codice è null
     */
    public Aula trovaAula( String codice ) {
        if( codice == null ) {
            return null;
        }
        for( Aula a : aule ){
            if( codice.equalsIgnoreCase( a.getCodice() ) ) {
                return a;
            }
        }
        return null;
    }

    /**
     * @brief Cerca un docente per e-mail, senza distinguere maiuscole e minuscole (A10).
     * @param email l'e-mail del docente, per esempio "rossi@unisa.it"
     * @return il docente trovato, oppure null se non esiste o se l'e-mail è null
     */
    public Docente trovaDocente( String email ) {
        if( email == null ) {
            return null;
        }
        for( Docente d : docenti ) {
            if( email.equalsIgnoreCase( d.getEmail() ) ) {
                return d;
            }
        }
        return null;
    }

    /**
     * @brief Cerca una prenotazione per identificativo.
     * @param id l'identificativo della prenotazione
     * @return la prenotazione trovata, oppure null se non esiste o se l'id è null
     */
    public Prenotazione trovaPrenotazione( String id ) {
        if (id == null) {
            return null;
        }
        for (Prenotazione p : prenotazioni){
            if (id.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }
}