package it.unisa.g14.archivio;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * @brief Legge e scrive l'archivio nel file JSON (NF1.1-NF1.6).
 *
 * Usa tre file nella stessa cartella:
 * - archivio.json: i dati correnti;
 * - archivio.json.bak: copia dello stato precedente, fatta prima di ogni salvataggio (NF1.6);
 * - archivio.danneggiato: il file che non si è riusciti a leggere, rinominato per non perderlo (NF1.5).
 * @author Alesio Uka
 */

public class ArchivioFile {
    /**
     * Percorso del file dei dati, per esempio "archivio.json"
     */
    private final Path percorso;

    /**
     * Percorso della copia di sicurezza, per esempio "archivio.json.bak"
     */
    private final Path percorsoBackup;

    /**
     * Percorso in cui si sposta un file che non si riesce a leggere.
     */
    private final Path percorsoDanneggiato;

    /**
     * Oggetto di Jackson che converte l'archivio in JSON e viceversa.
     */
    private final ObjectMapper mapper;

    /**
     * true se all'ultimo carica() il file era danneggiato ed è stato rinominato.
     */
    private boolean fileEraDanneggiato;

    /**
     * Nome della risorsa con l'archivio da usare al primo avvio (es. "aule-unisa.json"), oppure null.
     * Si cerca nello stesso package di questa classe, quindi anche dentro il file .jar.
     */
    private final String risorsaIniziale;

    /**
     * @param percorso il file dei dati, per esempio Path.of( "archivio.json" )
     * @brief Prepara la lettura e la scrittura dell'archivio nel file indicato.
     */
    public ArchivioFile(Path percorso) {
        this(percorso, null);
    }

    /**
     * @brief Come il costruttore con un solo parametro, ma al primo avvio parte da un archivio iniziale.
     *
     * Se il file dei dati non esiste ancora, carica() restituisce l'archivio letto dalla risorsa
     * indicata (per esempio le aule del campus) invece di un archivio vuoto.
     * @param percorso il file dei dati, per esempio Path.of( "archivio.json" )
     * @param risorsaIniziale nome della risorsa JSON nel package archivio, oppure null per partire vuoti
     */
    public ArchivioFile(Path percorso, String risorsaIniziale) {
        this.percorso = percorso;
        this.risorsaIniziale = risorsaIniziale;
        this.percorsoBackup = percorso.resolveSibling(percorso.getFileName() + ".bak");
        this.percorsoDanneggiato = percorso.resolveSibling("archivio.danneggiato");
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())                         //LocalDate e LocalTime
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)      //date come "2026-12-09", ora come "09:00:00"
                .enable(SerializationFeature.INDENT_OUTPUT)                   //file leggibile a mano
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);  //campi in più nel file: ignorati

    }

    /**
     * @brief Carica l'archivio all'avvio (UC4.1).
     *
     * - File presente e leggibile: restituisce i dati letti (NF1.3).
     * - File assente: restituisce un archivio vuoto (NF1.4), oppure l'archivio iniziale se nel
     *   costruttore è stata indicata una risorsa (al primo avvio ci sono già le aule del campus).
     * - File danneggiato: lo rinomina in archivio.danneggiato e restituisce un archivio vuoto (NF1.5);
     *   dopo la chiamata fileEraDanneggiato() restituisce true, così la grafica può avvisare il Gestore.
     *
     * @return l'archivio letto, oppure un archivio vuoto
     */
    public Archivio carica() {
        fileEraDanneggiato = false;
        if( !Files.exists( percorso ) ) {
            return archivioIniziale();
        }
        try {
            return mapper.readValue( percorso.toFile(), Archivio.class );
        } catch( IOException e ) {
            fileEraDanneggiato = true;
            try {
                Files.move( percorso, percorsoDanneggiato, StandardCopyOption.REPLACE_EXISTING );
            } catch( IOException ignorata ) {
                // se non si riesce nemmeno a rinominarlo, si parte comunque con un archivio vuoto
            }
            return new Archivio();
        }
    }

    /**
     * @brief Legge l'archivio iniziale dalla risorsa indicata nel costruttore.
     * @return l'archivio iniziale, oppure un archivio vuoto se non c'è la risorsa o non si riesce a leggerla
     */
    private Archivio archivioIniziale() {
        if( risorsaIniziale == null ) {
            return new Archivio();
        }
        try( InputStream dati = ArchivioFile.class.getResourceAsStream( risorsaIniziale ) ) {
            if( dati == null ) {
                return new Archivio();
            }
            return mapper.readValue( dati, Archivio.class );
        } catch( IOException e ) {
            return new Archivio();
        }
    }

    /**
     * @brief Salva l'archivio su file (NF1.2).
     *
     * Prima copia il file attuale in archivio.json.bak (NF1.6), poi scrive i dati in un file
     * temporaneo e solo alla fine lo mette al posto di archivio.json: se la scrittura si
     * interrompe, il file vecchio resta intatto.
     *
     * @param archivio l'archivio da salvare
     * @throws IOException se la copia o la scrittura non riescono; il servizio che chiama
     *         deve allora annullare la modifica in memoria e mostrare un errore
     */
    public void salva( Archivio archivio ) throws IOException {
        Path cartella = percorso.toAbsolutePath().getParent();
        if(cartella != null) {
            Files.createDirectories(cartella);
        }
        if(Files.exists(percorso)) {
            Files.copy(percorso, percorsoBackup, StandardCopyOption.REPLACE_EXISTING);
        }
        Path temporaneo = percorso.resolveSibling(percorso.getFileName() + ".tmp");
        mapper.writeValue(temporaneo.toFile(), archivio);
        Files.move(temporaneo, percorso, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * @brief Dice se all'ultimo caricamento il file era danneggiato (NF1.5).
     * @return true se il file è stato rinominato in archivio.danneggiato
     */
    public boolean fileEraDanneggiato() {
        return fileEraDanneggiato;
    }
}