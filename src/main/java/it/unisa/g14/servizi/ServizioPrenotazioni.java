package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.ConflittoException;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce le prenotazioni: inserimento singolo e ricorrente, cambio aula,
 *        cancellazione, ricerca delle aule libere ed elenco (UC3.1-UC3.8).
 *
 * E' l'unica classe che la grafica usa per le prenotazioni. Ogni metodo che
 * modifica i dati segue sempre lo stesso schema:
 * 1. controlla i dati e, se non vanno bene, lancia DatiNonValidiException;
 * 2. chiede a ControlloSovrapposizioni se c'e' un conflitto e, se c'e', lancia
 *    ConflittoException;
 * 3. modifica la lista delle prenotazioni in Archivio;
 * 4. salva su file con ArchivioFile (NF1.2); se il salvataggio non riesce,
 *    annulla la modifica in memoria, cosi' memoria e file restano uguali.
 * @author Alessandro Ruocco
 */
public class ServizioPrenotazioni {

    /** Prima ora di inizio possibile (ED3.2). */
    private static final LocalTime PRIMA_ORA = LocalTime.of(8, 0);
    /** Ultima ora di fine possibile (ED3.2). */
    private static final LocalTime ULTIMA_ORA = LocalTime.of(20, 0);

    /** Dati in memoria: aule, docenti e prenotazioni (classe di Alesio). */
    private final Archivio archivio;
    /** Salvataggio dell'archivio nel file JSON (classe di Alesio). */
    private final ArchivioFile file;
    /** Controllo delle sovrapposizioni (UC3.3). */
    private final ControlloSovrapposizioni controllo;

    /**
     * @brief Crea il servizio collegato ad archivio, file e controllo delle sovrapposizioni.
     *
     * @param archivio  i dati in memoria
     * @param file      il gestore del file su cui salvare
     * @param controllo il controllo delle sovrapposizioni, creato sullo stesso archivio
     */
    public ServizioPrenotazioni(Archivio archivio, ArchivioFile file, ControlloSovrapposizioni controllo) {
        this.archivio = archivio;
        this.file = file;
        this.controllo = controllo;
    }

    /**
     * @brief Inserisce una prenotazione singola e salva su file (UC3.1, FI3.1).
     *
     * Controlli, nell'ordine:
     * - tutti i campi presenti (ED3.1);
     * - aula e docente esistono nell'archivio, aula agibile (FI1.9);
     * - ore intere, inizio dalle 08:00 alle 19:00, fine dalle 09:00 alle 20:00,
     *   fine dopo l'inizio (ED3.2);
     * - data non passata e, se e' oggi, ora di inizio non passata (ED3.3);
     * - nessuna sovrapposizione su aula e docente (UC3.3, FI3.3, FI3.4).
     *
     * @param p la prenotazione da inserire, creata con il costruttore di Prenotazione
     * @throws DatiNonValidiException se un dato manca o non rispetta le regole sopra
     * @throws ConflittoException     se l'aula o il docente sono gia' occupati; il messaggio
     *                                dice quale dei due e con quale prenotazione
     */
    public void inserisci(Prenotazione p) throws DatiNonValidiException, ConflittoException {
        // da implementare entro il 14/12
    }

    /**
     * @brief Inserisce una prenotazione ricorrente settimanale e salva su file (UC3.2, FI3.2).
     *
     * Crea un'occorrenza ogni 7 giorni, dalla data di prima fino a termine compreso,
     * tutte con lo stesso idSerie (ED3.5) e lo stesso orario.
     * Tutto o niente (A5, FI3.5): prima controlla tutte le date e, se anche una sola
     * e' in conflitto, non salva nessuna occorrenza.
     *
     * @param prima   la prima occorrenza della serie, con tutti i dati
     * @param termine l'ultima data possibile della serie, compresa
     * @return il numero di occorrenze create
     * @throws DatiNonValidiException se i dati di prima non sono validi (come in inserisci)
     *                                o se termine non viene dopo la prima data (ED3.4)
     * @throws ConflittoException     se almeno una data e' in conflitto; il messaggio
     *                                elenca tutte le date in conflitto (FI3.5)
     */
    public int inserisciSerie(Prenotazione prima, LocalDate termine)
            throws DatiNonValidiException, ConflittoException {
        return 0; // da implementare entro il 14/12
    }

    /**
     * @brief Sposta una prenotazione in un'altra aula e salva su file (UC3.8, FI3.14).
     *
     * Docente, data e orario restano uguali. Se la prenotazione fa parte di una
     * serie, il cambio vale solo per quella data. Il controllo delle sovrapposizioni
     * guarda solo l'aula (verifica con soloAula = true), perche' il docente non cambia.
     * Se il salvataggio non riesce, la prenotazione torna all'aula di prima (UC3.8, 5a).
     *
     * @param id        l'identificativo della prenotazione da spostare
     * @param nuovaAula il codice della nuova aula
     * @throws DatiNonValidiException se la prenotazione o l'aula non esistono, se l'aula
     *                                e' quella attuale o non e' agibile (FI1.9)
     * @throws ConflittoException     se la nuova aula e' occupata in quella fascia oraria
     */
    public void cambiaAula(String id, String nuovaAula) throws DatiNonValidiException, ConflittoException {
        // da implementare entro il 14/12
    }

    /**
     * @brief Cancella una sola prenotazione e salva su file (UC3.6, FI3.10).
     *
     * Se fa parte di una serie, le altre occorrenze restano.
     *
     * @param id l'identificativo della prenotazione da cancellare
     */
    public void cancella(String id) {
        // da implementare entro il 14/12
    }

    /**
     * @brief Cancella le occorrenze future di una serie e salva su file (UC3.7, FI3.11).
     *
     * Sono "future" le occorrenze con data uguale o successiva a oggi;
     * quelle gia' passate restano nell'archivio.
     *
     * @param idSerie l'identificativo della serie
     */
    public void cancellaSerie(String idSerie) {
        // da implementare entro il 14/12
    }

    /**
     * @brief Cerca le aule libere in una data e fascia oraria (UC3.4, FI3.6).
     *
     * Restituisce le aule agibili (FI1.9) che non hanno prenotazioni sovrapposte
     * alla fascia indicata, usando la stessa regola di ControlloSovrapposizioni.
     *
     * @param data   il giorno da controllare
     * @param inizio l'ora di inizio della fascia
     * @param fine   l'ora di fine della fascia
     * @return le aule libere, ordinate per codice; una lista vuota se non ce ne sono
     */
    public List<Aula> cercaAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine) {
        return new ArrayList<>(); // da implementare entro il 14/12
    }

    /**
     * @brief Restituisce le prenotazioni, con filtro facoltativo per aula e per docente (UC3.5).
     *
     * Ordine: data, ora di inizio e, a parita', codice dell'aula (FI3.7).
     *
     * @param filtroAula    codice dell'aula da mostrare (FI3.8), oppure null per tutte
     * @param filtroDocente e-mail del docente da mostrare (FI3.9), oppure null per tutti
     * @return le prenotazioni corrispondenti, nell'ordine indicato; una lista vuota se non ce ne sono
     */
    public List<Prenotazione> elenca(String filtroAula, String filtroDocente) {
        return new ArrayList<>(); // da implementare entro il 14/12
    }
}
