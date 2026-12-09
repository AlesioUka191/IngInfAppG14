package it.unisa.g14.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test di ServizioAule: inserimento, modifica, cancellazione, ricerca e annullamento (UC1.1-UC1.5).
 * @author Alesio Uka
 */
class ServizioAuleTest {

    /** Cartella vuota creata da JUnit per ogni test. */
    @TempDir
    Path cartella;

    /** Archivio in memoria usato dal servizio. */
    private Archivio archivio;

    /** Servizio con un file che si salva normalmente. */
    private ServizioAule servizio;

    /** @brief Prima di ogni test crea un archivio vuoto e il servizio. */
    @BeforeEach
    void prepara() {
        archivio = new Archivio();
        servizio = new ServizioAule( archivio, new ArchivioFile( cartella.resolve( "archivio.json" ) ) );
    }

    /** @brief Crea un servizio sullo stesso archivio, ma con un file che non si può salvare. */
    private ServizioAule servizioCheNonSalva() throws IOException {
        Path nonUnaCartella = cartella.resolve( "nonUnaCartella" );
        Files.writeString( nonUnaCartella, "x" );
        return new ServizioAule( archivio, new ArchivioFile( nonUnaCartella.resolve( "archivio.json" ) ) );
    }

    /** @brief Crea una prenotazione nell'aula indicata. */
    private Prenotazione prenotazioneIn( String codiceAula ) {
        return new Prenotazione( codiceAula, "v.zampoli@unisa.it", TipoAttivita.LEZIONE, "Analisi 2",
                LocalDate.now().plusDays( 7 ), LocalTime.of( 9, 0 ), LocalTime.of( 11, 0 ) );
    }

    /** @brief Un'aula valida viene aggiunta e salvata su file (FI1.1, NF1.2). */
    @Test
    void inserisciAggiungeESalva() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );

        assertEquals( 1, servizio.elenco().size() );
        Archivio riletto = new ArchivioFile( cartella.resolve( "archivio.json" ) ).carica();
        assertNotNull( riletto.trovaAula( "A1" ) );
    }

    /** @brief Un codice già usato viene rifiutato, anche con maiuscole diverse (ED1.2). */
    @Test
    void inserisciCodiceGiaPresenteVieneRifiutato() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );

        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( new Aula( "a1", "Altra aula", "F2", 1, 30 ) ) );
        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief Codice, nome ed edificio sono obbligatori (ED1.1). */
    @Test
    void inserisciRifiutaDatiMancanti() {
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( null ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Aula( "", "Aula", "F3", 0, 50 ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Aula( "A1", " ", "F3", 0, 50 ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Aula( "A1", "Aula", null, 0, 50 ) ) );
        assertTrue( servizio.elenco().isEmpty() );
    }

    /** @brief La capienza deve essere maggiore di zero (ED1.1). */
    @Test
    void inserisciRifiutaCapienzaNonPositiva() {
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Aula( "A1", "Aula", "F3", 0, 0 ) ) );
        assertThrows( DatiNonValidiException.class, () -> servizio.inserisci( new Aula( "A1", "Aula", "F3", 0, -5 ) ) );
    }

    /** @brief Se il salvataggio fallisce l'aula non resta nell'archivio. */
    @Test
    void inserisciSeIlSalvataggioFallisceNonAggiunge() throws Exception {
        ServizioAule s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class, () -> s.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) ) );
        assertTrue( archivio.getAule().isEmpty() );
    }

    /** @brief modifica cambia nome, edificio, piano, capienza e agibilità (FI1.2). */
    @Test
    void modificaCambiaIDati() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );
        Aula nuova = new Aula( "A1", "Aula Grande", "F2", 1, 150 );
        nuova.setAgibile( false );

        servizio.modifica( nuova );

        Aula a = archivio.trovaAula( "A1" );
        assertEquals( "Aula Grande", a.getNome() );
        assertEquals( "F2", a.getEdificio() );
        assertEquals( 1, a.getPiano() );
        assertEquals( 150, a.getCapienza() );
        assertFalse( a.isAgibile() );
        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief Non si può modificare un'aula che non esiste. */
    @Test
    void modificaAulaInesistenteVieneRifiutata() {
        assertThrows( DatiNonValidiException.class,
                () -> servizio.modifica( new Aula( "Z9", "Aula", "F3", 0, 50 ) ) );
    }

    /** @brief Se il salvataggio fallisce la modifica viene annullata. */
    @Test
    void modificaSeIlSalvataggioFallisceRipristinaIDati() throws Exception {
        Aula originale = new Aula( "A1", "Aula Magna", "F3", 0, 200 );
        archivio.getAule().add( originale );
        ServizioAule s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class,
                () -> s.modifica( new Aula( "A1", "Aula Grande", "F2", 1, 150 ) ) );
        assertEquals( "Aula Magna", originale.getNome() );
        assertEquals( "F3", originale.getEdificio() );
        assertEquals( 200, originale.getCapienza() );
    }

    /** @brief cancella toglie l'aula e solo le sue prenotazioni (FI1.3). */
    @Test
    void cancellaTogliAulaESuePrenotazioni() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );
        servizio.inserisci( new Aula( "B2", "Laboratorio", "F2", 1, 30 ) );
        Prenotazione inA1 = prenotazioneIn( "A1" );
        Prenotazione inB2 = prenotazioneIn( "B2" );
        archivio.getPrenotazioni().add( inA1 );
        archivio.getPrenotazioni().add( inB2 );

        servizio.cancella( "a1" );

        assertNull( archivio.trovaAula( "A1" ) );
        assertFalse( archivio.getPrenotazioni().contains( inA1 ) );
        assertTrue( archivio.getPrenotazioni().contains( inB2 ) );
    }

    /** @brief Cancellare un'aula che non esiste non cambia niente. */
    @Test
    void cancellaAulaInesistenteNonFaNiente() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );

        servizio.cancella( "Z9" );

        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief Se il salvataggio fallisce l'aula e le sue prenotazioni tornano al loro posto. */
    @Test
    void cancellaSeIlSalvataggioFallisceRipristinaTutto() throws Exception {
        Aula a = new Aula( "A1", "Aula Magna", "F3", 0, 200 );
        Prenotazione p = prenotazioneIn( "A1" );
        archivio.getAule().add( a );
        archivio.getPrenotazioni().add( p );
        ServizioAule s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class, () -> s.cancella( "A1" ) );
        assertSame( a, archivio.trovaAula( "A1" ) );
        assertTrue( archivio.getPrenotazioni().contains( p ) );
    }

    /** @brief elenco restituisce una copia: modificarla non cambia l'archivio (FI1.4). */
    @Test
    void elencoRestituisceUnaCopia() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );

        List<Aula> lista = servizio.elenco();
        lista.clear();

        assertEquals( 1, servizio.elenco().size() );
    }

    /** @brief cerca trova per parte di codice, nome o edificio, senza distinguere maiuscole (FI1.5-FI1.6). */
    @Test
    void cercaPerCodiceNomeOEdificio() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );
        servizio.inserisci( new Aula( "B2", "Laboratorio", "F2", 1, 30 ) );

        assertEquals( 1, servizio.cerca( "magna" ).size() );
        assertEquals( "B2", servizio.cerca( "LAB" ).get( 0 ).getCodice() );
        assertEquals( 1, servizio.cerca( "f2" ).size() );
        assertTrue( servizio.cerca( "zzz" ).isEmpty() );
        assertEquals( 2, servizio.cerca( "" ).size() );
    }

    /** @brief cercaPerCapienza tiene solo le aule agibili con almeno i posti richiesti (FI1.7). */
    @Test
    void cercaPerCapienzaTieneSoloAuleAgibiliEAbbastanzaGrandi() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );
        servizio.inserisci( new Aula( "B2", "Laboratorio", "F2", 1, 30 ) );
        servizio.inserisci( new Aula( "C3", "Aula C3", "F1", 2, 150 ) );
        servizio.setAgibile( "C3", false );

        List<Aula> risultato = servizio.cercaPerCapienza( 100 );

        assertEquals( 1, risultato.size() );
        assertEquals( "A1", risultato.get( 0 ).getCodice() );
    }

    /** @brief setAgibile cambia lo stato dell'aula (FI1.9). */
    @Test
    void setAgibileCambiaLoStato() throws Exception {
        servizio.inserisci( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );

        servizio.setAgibile( "a1", false );

        assertFalse( archivio.trovaAula( "A1" ).isAgibile() );
    }
}