package it.unisa.g14.modello;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * @brief Una prenotazione di un'aula per un docente, in un giorno e in una fascia oraria (ED3.1).
 *
 * La classe contiene solo i dati: i controlli (ore intere 08-20, niente date
 * passate, sovrapposizioni) li fa ServizioPrenotazioni, che in caso di errore
 * lancia DatiNonValidiException o ConflittoException.
 *
 * Aula e docente sono salvati con il loro identificativo (codice dell'aula ed
 * e-mail del docente) e non come oggetti: cosi' il file dell'archivio resta
 * semplice e non duplica i dati di aule e docenti.
 *
 * Una prenotazione ricorrente non e' una classe a parte: e' un insieme di
 * prenotazioni normali con lo stesso idSerie (ED3.5).
 * @author Alessandro Ruocco
 */
public class Prenotazione {

    /** Identificativo univoco, generato nel costruttore. */
    private String id;
    /** Codice dell'aula prenotata (si puo' cambiare con setCodiceAula, UC3.8). */
    private String codiceAula;
    /** E-mail istituzionale del docente. */
    private String emailDocente;
    /** Tipo dell'attivita': lezione, esame, ... */
    private TipoAttivita tipo;
    /** Nome dell'attivita', per esempio "Analisi 1". */
    private String nomeAttivita;
    /** Giorno della prenotazione. */
    private LocalDate data;
    /** Ora di inizio (ora intera, dalle 08:00 alle 19:00). */
    private LocalTime inizio;
    /** Ora di fine (ora intera, dalle 09:00 alle 20:00). */
    private LocalTime fine;
    /** Serie a cui appartiene; null se la prenotazione e' singola (ED3.5). */
    private String idSerie;

    /**
     * @brief Costruttore vuoto, usato solo da Jackson per leggere il file dell'archivio.
     *
     * Jackson crea l'oggetto vuoto e poi riempie i campi con i valori letti.
     * Nel resto del programma si usa l'altro costruttore.
     */
    public Prenotazione() {
    }

    /**
     * @brief Crea una nuova prenotazione singola, con un id nuovo e senza serie.
     *
     * @param codiceAula   codice dell'aula da prenotare
     * @param emailDocente e-mail del docente
     * @param tipo         tipo dell'attivita'
     * @param nomeAttivita nome dell'attivita'
     * @param data         giorno della prenotazione
     * @param inizio       ora di inizio
     * @param fine         ora di fine
     */
    public Prenotazione(String codiceAula, String emailDocente, TipoAttivita tipo,
                        String nomeAttivita, LocalDate data, LocalTime inizio, LocalTime fine) {
        // UUID: un codice casuale di 36 caratteri, in pratica impossibile da ripetere.
        // Non serve salvare un contatore tra un avvio e l'altro.
        this.id = UUID.randomUUID().toString();
        this.codiceAula = codiceAula;
        this.emailDocente = emailDocente;
        this.tipo = tipo;
        this.nomeAttivita = nomeAttivita;
        this.data = data;
        this.inizio = inizio;
        this.fine = fine;
        this.idSerie = null; // singola finche' ServizioPrenotazioni non la mette in una serie
    }

    /** @brief Restituisce l'identificativo univoco. @return l'id */
    public String getId() {
        return id;
    }

    /** @brief Restituisce il codice dell'aula. @return il codice dell'aula */
    public String getCodiceAula() {
        return codiceAula;
    }

    /** @brief Restituisce l'e-mail del docente. @return l'e-mail del docente */
    public String getEmailDocente() {
        return emailDocente;
    }

    /** @brief Restituisce il tipo dell'attivita'. @return il tipo */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /** @brief Restituisce il nome dell'attivita'. @return il nome dell'attivita' */
    public String getNomeAttivita() {
        return nomeAttivita;
    }

    /** @brief Restituisce il giorno della prenotazione. @return la data */
    public LocalDate getData() {
        return data;
    }

    /** @brief Restituisce l'ora di inizio. @return l'ora di inizio */
    public LocalTime getInizio() {
        return inizio;
    }

    /** @brief Restituisce l'ora di fine. @return l'ora di fine */
    public LocalTime getFine() {
        return fine;
    }

    /** @brief Restituisce la serie di appartenenza. @return l'idSerie, oppure null se e' singola */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Sposta la prenotazione in un'altra aula (UC3.8).
     *
     * Non controlla le sovrapposizioni: lo fa ServizioPrenotazioni.cambiaAula
     * prima di chiamare questo metodo.
     *
     * @param codiceAula codice della nuova aula
     */
    public void setCodiceAula(String codiceAula) {
        this.codiceAula = codiceAula;
    }

    /**
     * @brief Inserisce la prenotazione in una serie ricorrente (ED3.5).
     *
     * Lo chiama ServizioPrenotazioni.inserisciSerie, che usa lo stesso idSerie
     * per tutte le occorrenze della serie.
     *
     * @param idSerie identificativo della serie
     */
    public void setIdSerie(String idSerie) {
        this.idSerie = idSerie;
    }

    /**
     * @brief Due prenotazioni sono uguali se hanno lo stesso id.
     * @param obj l'oggetto da confrontare
     * @return true se obj è una prenotazione con lo stesso id
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Prenotazione))
            return false;
        Prenotazione other = (Prenotazione) obj;
        if (id == null)
            return other.id == null;
        return id.equals(other.id);
    }

    /**
     * @brief Coerente con equals: prenotazioni con lo stesso id hanno lo stesso hashCode.
     * @return l'hashCode dell'id
     */
    @Override
    public int hashCode() {
        if (id == null)
            return 0;
        return id.hashCode();
    }

    /**
     * @brief Descrizione breve, ad esempio "2026-12-14 09:00-11:00 aula A1".
     * @return data, orario e aula della prenotazione
     */
    @Override
    public String toString() {
        return data + " " + inizio + "-" + fine + " aula " + codiceAula;
    }
}
