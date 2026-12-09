package it.unisa.g14.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test di ServizioDocenti: inserimento, modifica, cancellazione, elenco, ricerca e annullamento (UC2.1-UC2.5).
 * @author Alesio Uka
 */
class ServizioDocentiTest {

    /** Cartella vuota creata da JUnit per ogni test. */
    @TempDir
    Path cartella;

    /** Archivio in memoria usato dal servizio. */
    private Archivio archivio;

    /** Servizio con un file che si salva normalmente. */
    private ServizioDocenti servizio;

    /** @brief Prima di ogni test crea un archivio vuoto e il servizio. */
    @BeforeEach
    void prepara() {
        archivio = new Archivio();
        servizio = new ServizioDocenti( archivio, new ArchivioFile( cartella.resolve( "archivio.json" ) ) );
    }

    /** @brief Crea un servizio sullo stesso archivio, ma con un file che non si può salvare. */
    private ServizioDocenti servizioCheNonSalva() throws IOException {
        Path nonUnaCartella = cartella.resolve( "nonUnaCartella" );
        Files.writeString( nonUnaCartella, "x" );
        return new ServizioDocenti( archivio, new ArchivioFile( nonUnaCartella.resolve( "archivio.json" ) ) );
    }

    /** @brief Un docente valido viene aggiunto e salvato su file (FI2.1, NF1.2). */
    @Test
    void inserisciAggiungeESalva() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );

        assertEquals( 1, servizio.elenco().size() );
        Archivio riletto = new ArchivioFile( cartella.resolve( "archivio.json" ) ).carica();
        assertNotNull( riletto.trovaDocente( "v.zampoli@unisa.it" ) );
    }

    /** @brief Un'e-mail già usata viene rifiutata, anche con maiuscole diverse (ED2.2). */
    @Test
    void inserisciEmailGiaPresenteVieneRifiutata() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );

        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( new Docente( "V.ZAMPOLI@UNISA.IT", "Altro", "Docente" ) ) );
        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief L'e-mail deve avere la forma nome@dominio.estensione (ED2.1). */
    @Test
    void inserisciRifiutaEmailNonValida() {
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( null, "Mario", "Rossi" ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( "", "Mario", "Rossi" ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( "rossi.unisa.it", "Mario", "Rossi" ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( "@unisa.it", "Mario", "Rossi" ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( "rossi@unisa", "Mario", "Rossi" ) ) );
        assertTrue( servizio.elenco().isEmpty() );
    }

    /** @brief Nome e cognome sono obbligatori (ED2.1). */
    @Test
    void inserisciRifiutaNomeOCognomeMancanti() {
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( null ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( "rossi@unisa.it", " ", "Rossi" ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Docente( "rossi@unisa.it", "Mario", null ) ) );
    }

    /** @brief Se il salvataggio fallisce il docente non resta nell'archivio. */
    @Test
    void inserisciSeIlSalvataggioFallisceNonAggiunge() throws Exception {
        ServizioDocenti s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class,
                () -> s.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) ) );
        assertTrue( archivio.getDocenti().isEmpty() );
    }

    /** @brief modifica cambia nome e cognome; il docente si trova anche con maiuscole diverse (FI2.2). */
    @Test
    void modificaCambiaNomeECognome() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );

        servizio.modifica( new Docente( "V.Zampoli@unisa.it", "Vito", "Vecchio" ) );

        Docente d = archivio.trovaDocente( "v.zampoli@unisa.it" );
        assertEquals( "Vito", d.getNome() );
        assertEquals( "Vecchio", d.getCognome() );
        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief Non si può modificare un docente che non esiste. */
    @Test
    void modificaDocenteInesistenteVieneRifiutata() {
        assertThrows( DatiNonValidiException.class,
                () -> servizio.modifica( new Docente( "nessuno@unisa.it", "Mario", "Rossi" ) ) );
    }

    /** @brief Se il salvataggio fallisce la modifica viene annullata. */
    @Test
    void modificaSeIlSalvataggioFallisceRipristinaIDati() throws Exception {
        Docente originale = new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" );
        archivio.getDocenti().add( originale );
        ServizioDocenti s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class,
                () -> s.modifica( new Docente( "v.zampoli@unisa.it", "Vito", "Vecchio" ) ) );
        assertEquals( "Vittorio", originale.getNome() );
        assertEquals( "Zampoli", originale.getCognome() );
    }

    /** @brief cancella toglie il docente (FI2.3). */
    @Test
    void cancellaTogliIlDocente() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );

        servizio.cancella( "V.ZAMPOLI@unisa.it" );

        assertTrue( servizio.elenco().isEmpty() );
    }

    /** @brief Cancellare un docente che non esiste non cambia niente. */
    @Test
    void cancellaDocenteInesistenteNonFaNiente() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );

        servizio.cancella( "nessuno@unisa.it" );

        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief elenco è ordinato per cognome e poi per nome (FI2.4). */
    @Test
    void elencoOrdinatoPerCognomeENome() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );
        servizio.inserisci( new Docente( "m.rossi@unisa.it", "Mario", "Rossi" ) );
        servizio.inserisci( new Docente( "l.bianchi@unisa.it", "Luca", "Bianchi" ) );
        servizio.inserisci( new Docente( "a.rossi@unisa.it", "Anna", "Rossi" ) );

        List<Docente> elenco = servizio.elenco();

        assertEquals( "Bianchi", elenco.get( 0 ).getCognome() );
        assertEquals( "Anna", elenco.get( 1 ).getNome() );
        assertEquals( "Mario", elenco.get( 2 ).getNome() );
        assertEquals( "Zampoli", elenco.get( 3 ).getCognome() );
    }

    /** @brief cerca trova per parte del cognome o per e-mail, senza distinguere maiuscole (FI2.5-FI2.6). */
    @Test
    void cercaPerCognomeOEmail() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );
        servizio.inserisci( new Docente( "m.rossi@unisa.it", "Mario", "Rossi" ) );
        servizio.inserisci( new Docente( "a.rossi@unisa.it", "Anna", "Rossi" ) );

        assertEquals( 2, servizio.cerca( "ROSS" ).size() );
        assertEquals( 1, servizio.cerca( "V.Zampoli@UNISA.it" ).size() );
        assertEquals( 3, servizio.cerca( "" ).size() );
    }

    /** @brief Cancellando un docente spariscono anche le sue prenotazioni (decisione 2). */
    @Disabled( "Da attivare quando ServizioDocenti.cancella toglie anche le prenotazioni del docente" )
    @Test
    void cancellaTogliAncheLePrenotazioniDelDocente() throws Exception {
        servizio.inserisci( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );
        archivio.getPrenotazioni().add( new Prenotazione( "A1", "v.zampoli@unisa.it", TipoAttivita.LEZIONE,
                "Analisi 2", LocalDate.now().plusDays( 7 ), LocalTime.of( 9, 0 ), LocalTime.of( 11, 0 ) ) );

        servizio.cancella( "v.zampoli@unisa.it" );

        assertTrue( archivio.getPrenotazioni().isEmpty() );
    }
}