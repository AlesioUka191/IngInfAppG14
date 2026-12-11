package it.unisa.g14.archivio;

import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Le tre liste dei dati in memoria: aule, docenti e prenotazioni.
 *
 * È l'unica fonte dei dati del programma. Le liste sono private (information hiding):
 * i getter restituiscono una copia, e si aggiunge o toglie un elemento solo con i
 * metodi aggiungi.../rimuovi... ArchivioFile salva e carica l'archivio dal file JSON.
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
     * @brief Restituisce i docenti.
     * @return una copia della lista: modificarla non cambia l'archivio
     */
    public List<Docente> getDocenti() { return new ArrayList<>(docenti); }

    /**
     * @brief Restituisce le aule.
     * @return una copia della lista: modificarla non cambia l'archivio
     */
    public List<Aula> getAule() { return new ArrayList<>(aule); }

    /**
     * @brief Restituisce le prenotazioni.
     * @return una copia della lista: modificarla non cambia l'archivio
     */
    public List<Prenotazione> getPrenotazioni() { return new ArrayList<>(prenotazioni); }

    /**
     * @brief Aggiunge un'aula all'archivio.
     * @param a l'aula da aggiungere (i controlli li fa ServizioAule)
     */
    public void aggiungiAula(Aula a) { aule.add(a); }

    /**
     * @brief Toglie un'aula dall'archivio.
     * @param a l'aula da togliere
     */
    public void rimuoviAula(Aula a) { aule.remove(a); }

    /**
     * @brief Aggiunge un docente all'archivio.
     * @param d il docente da aggiungere (i controlli li fa ServizioDocenti)
     */
    public void aggiungiDocente(Docente d) { docenti.add(d); }

    /**
     * @brief Toglie un docente dall'archivio.
     * @param d il docente da togliere
     */
    public void rimuoviDocente(Docente d) { docenti.remove(d); }

    /**
     * @brief Aggiunge una prenotazione all'archivio.
     * @param p la prenotazione da aggiungere (i controlli li fa ServizioPrenotazioni)
     */
    public void aggiungiPrenotazione(Prenotazione p) { prenotazioni.add(p); }

    /**
     * @brief Toglie una prenotazione dall'archivio.
     * @param p la prenotazione da togliere
     */
    public void rimuoviPrenotazione(Prenotazione p) { prenotazioni.remove(p); }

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