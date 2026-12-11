package it.unisa.g14.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.ConflittoException;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test di ServizioPrenotazioni: singole, serie "tutto o niente", cambio aula, cancellazione, aule libere (UC3.1-UC3.8).
 * @author Alesio Uka
 */
class ServizioPrenotazioniTest {

    /** Cartella vuota creata da JUnit per ogni test. */
    @TempDir
    Path cartella;

    /** Giorno usato nei test: sempre nel futuro. */
    private final LocalDate giorno = LocalDate.now().plusDays( 7 );

    /** Archivio con 3 aule (C3 non agibile) e 2 docenti. */
    private Archivio archivio;

    /** Oggetto da testare. */
    private ServizioPrenotazioni servizio;

    /** @brief Crea una prenotazione con ore intere. */
    private Prenotazione pren( String aula, String email, LocalDate data, int da, int a ) {
        return new Prenotazione( aula, email, TipoAttivita.LEZIONE, "Prova",
                data, LocalTime.of( da, 0 ), LocalTime.of( a, 0 ) );
    }

    /** @brief Restituisce le prenotazioni che fanno parte di una serie. */
    private List<Prenotazione> prenotazioniDellaSerie() {
        List<Prenotazione> serie = new ArrayList<>();
        for ( Prenotazione p : archivio.getPrenotazioni() ) {
            if ( p.getIdSerie() != null ) {
                serie.add( p );
            }
        }
        return serie;
    }

    /** @brief Prima di ogni test prepara aule, docenti e servizio. */
    @BeforeEach
    void prepara() {
        archivio = new Archivio();
        archivio.aggiungiAula( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );
        archivio.aggiungiAula( new Aula( "B2", "Laboratorio", "F2", 1, 50 ) );
        Aula c3 = new Aula( "C3", "Aula C3", "F1", 2, 100 );
        c3.setAgibile( false );
        archivio.aggiungiAula( c3 );
        archivio.aggiungiDocente( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );
        archivio.aggiungiDocente( new Docente( "m.rossi@unisa.it", "Mario", "Rossi" ) );
        servizio = new ServizioPrenotazioni( archivio,
                new ArchivioFile( cartella.resolve( "archivio.json" ) ),
                new ControlloSovrapposizioni( archivio ) );
    }

    /** @brief Una prenotazione valida viene aggiunta (UC3.1). */
    @Test
    void inserisciAggiungeLaPrenotazione() throws Exception {
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ) );

        assertEquals( 1, archivio.getPrenotazioni().size() );
    }

    /** @brief Aula occupata: ConflittoException e nessuna aggiunta (FI3.3). */
    @Test
    void inserisciConAulaOccupataLanciaConflitto() throws Exception {
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ) );

        assertThrows( ConflittoException.class,
                () -> servizio.inserisci( pren( "A1", "m.rossi@unisa.it", giorno, 11, 13 ) ) );
        assertEquals( 1, archivio.getPrenotazioni().size() );
    }

    /** @brief Docente occupato in un'altra aula: ConflittoException (FI3.4). */
    @Test
    void inserisciConDocenteOccupatoLanciaConflitto() throws Exception {
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ) );

        assertThrows( ConflittoException.class,
                () -> servizio.inserisci( pren( "B2", "v.zampoli@unisa.it", giorno, 11, 13 ) ) );
    }

    /** @brief Aula o docente inesistenti vengono rifiutati. */
    @Test
    void inserisciConAulaODocenteInesistentiVieneRifiutata() {
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "Z9", "v.zampoli@unisa.it", giorno, 10, 12 ) ) );
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "A1", "nessuno@unisa.it", giorno, 10, 12 ) ) );
    }

    /** @brief Fuori dall'orario 8-20, o con la fine prima dell'inizio: rifiutata (ED3.2). */
    @Test
    void inserisciFuoriOrarioVieneRifiutata() {
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 7, 9 ) ) );
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 19, 21 ) ) );
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 12, 11 ) ) );
    }

    /** @brief Una serie di 4 settimane crea 4 prenotazioni con lo stesso idSerie (UC3.2, ED3.5). */
    @Test
    void inserisciSerieCreaUnaPrenotazionePerSettimana() throws Exception {
        int create = servizio.inserisciSerie( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ), giorno.plusWeeks( 3 ) );

        assertEquals( 4, create );
        List<Prenotazione> serie = prenotazioniDellaSerie();
        assertEquals( 4, serie.size() );
        String idSerie = serie.get( 0 ).getIdSerie();
        for ( Prenotazione p : serie ) {
            assertEquals( idSerie, p.getIdSerie() );
        }
    }

    /** @brief Se anche una sola data della serie è occupata non si aggiunge niente (FI3.5). */
    @Test
    void inserisciSerieConUnaDataOccupataNonAggiungeNiente() throws Exception {
        servizio.inserisci( pren( "A1", "m.rossi@unisa.it", giorno.plusWeeks( 2 ), 10, 12 ) );

        assertThrows( ConflittoException.class,
                () -> servizio.inserisciSerie( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ), giorno.plusWeeks( 3 ) ) );
        assertEquals( 1, archivio.getPrenotazioni().size() );
    }

    /** @brief cancella toglie solo la prenotazione indicata (UC3.6). */
    @Test
    void cancellaTogliSoloQuellaPrenotazione() throws Exception {
        Prenotazione p = pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 );
        Prenotazione q = pren( "B2", "m.rossi@unisa.it", giorno, 10, 12 );
        servizio.inserisci( p );
        servizio.inserisci( q );

        servizio.cancella( p.getId() );

        assertEquals( 1, archivio.getPrenotazioni().size() );
        assertNotNull( archivio.trovaPrenotazione( q.getId() ) );
    }

    /** @brief cancellaSerie toglie tutte le date della serie e lascia le altre (UC3.7). */
    @Test
    void cancellaSerieTogliTutteLeDateDellaSerie() throws Exception {
        servizio.inserisciSerie( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ), giorno.plusWeeks( 3 ) );
        servizio.inserisci( pren( "A1", "m.rossi@unisa.it", giorno, 14, 16 ) );
        String idSerie = prenotazioniDellaSerie().get( 0 ).getIdSerie();

        servizio.cancellaSerie( idSerie );

        assertEquals( 1, archivio.getPrenotazioni().size() );
        assertTrue( prenotazioniDellaSerie().isEmpty() );
    }

    /** @brief cambiaAula cambia solo la data scelta, le altre della serie restano (UC3.8). */
    @Test
    void cambiaAulaCambiaSoloQuellaData() throws Exception {
        servizio.inserisciSerie( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ), giorno.plusWeeks( 2 ) );
        Prenotazione scelta = prenotazioniDellaSerie().get( 0 );

        servizio.cambiaAula( scelta.getId(), "B2" );

        for ( Prenotazione p : prenotazioniDellaSerie() ) {
            if ( p.getId().equals( scelta.getId() ) ) {
                assertEquals( "B2", p.getCodiceAula() );
            } else {
                assertEquals( "A1", p.getCodiceAula() );
            }
        }
    }

    /** @brief Non si può spostare una prenotazione in un'aula occupata (UC3.8). */
    @Test
    void cambiaAulaVersoAulaOccupataLanciaConflitto() throws Exception {
        Prenotazione p = pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 );
        servizio.inserisci( p );
        servizio.inserisci( pren( "B2", "m.rossi@unisa.it", giorno, 10, 12 ) );

        assertThrows( ConflittoException.class, () -> servizio.cambiaAula( p.getId(), "B2" ) );
        assertEquals( "A1", archivio.trovaPrenotazione( p.getId() ).getCodiceAula() );
    }

    /** @brief Le aule libere escludono quelle occupate e quelle non agibili (FI3.6). */
    @Test
    void cercaAuleLibereEscludeOccupateENonAgibili() throws Exception {
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ) );

        List<String> codici = new ArrayList<>();
        for ( Aula a : servizio.cercaAuleLibere( giorno, LocalTime.of( 10, 0 ), LocalTime.of( 12, 0 ) ) ) {
            codici.add( a.getCodice() );
        }

        assertTrue( codici.contains( "B2" ) );
        assertFalse( codici.contains( "A1" ) );
        assertFalse( codici.contains( "C3" ) );
    }

    /** @brief elenca filtra per aula; null vuol dire "qualsiasi" (FI3.7). */
    @Test
    void elencaFiltraPerAula() throws Exception {
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ) );
        servizio.inserisci( pren( "B2", "m.rossi@unisa.it", giorno, 10, 12 ) );

        assertEquals( 1, servizio.elenca( "A1", null ).size() );
        assertEquals( 2, servizio.elenca( null, null ).size() );
    }

    /** @brief Crea un servizio sullo stesso archivio, ma con un file che non si può salvare. */
    private ServizioPrenotazioni servizioCheNonSalva() throws IOException {
        Path nonUnaCartella = cartella.resolve( "nonUnaCartella" );
        Files.writeString( nonUnaCartella, "x" );
        return new ServizioPrenotazioni( archivio,
                new ArchivioFile( nonUnaCartella.resolve( "archivio.json" ) ),
                new ControlloSovrapposizioni( archivio ) );
    }

    /** @brief Se il salvataggio fallisce la prenotazione non resta nell'archivio (NF1.2). */
    @Test
    void inserisciSeIlSalvataggioFallisceNonAggiunge() throws Exception {
        ServizioPrenotazioni s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class,
                () -> s.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ) ) );
        assertTrue( archivio.getPrenotazioni().isEmpty() );
    }

    /** @brief Se il salvataggio della serie fallisce non resta nessuna occorrenza (FI3.5). */
    @Test
    void inserisciSerieSeIlSalvataggioFallisceNonAggiungeNiente() throws Exception {
        ServizioPrenotazioni s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class,
                () -> s.inserisciSerie( pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 ), giorno.plusWeeks( 3 ) ) );
        assertTrue( archivio.getPrenotazioni().isEmpty() );
    }

    /** @brief Se il salvataggio fallisce la prenotazione torna nell'aula di prima (UC3.8, 5a). */
    @Test
    void cambiaAulaSeIlSalvataggioFallisceTornaAllAulaDiPrima() throws Exception {
        Prenotazione p = pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 );
        servizio.inserisci( p );
        ServizioPrenotazioni s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class, () -> s.cambiaAula( p.getId(), "B2" ) );
        assertEquals( "A1", archivio.trovaPrenotazione( p.getId() ).getCodiceAula() );
    }

    /** @brief Se il salvataggio fallisce la prenotazione cancellata torna nell'archivio. */
    @Test
    void cancellaSeIlSalvataggioFallisceLaPrenotazioneResta() throws Exception {
        Prenotazione p = pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 );
        servizio.inserisci( p );
        ServizioPrenotazioni s = servizioCheNonSalva();

        assertThrows( SalvataggioException.class, () -> s.cancella( p.getId() ) );
        assertNotNull( archivio.trovaPrenotazione( p.getId() ) );
    }

    /** @brief Una prenotazione in una data passata viene rifiutata (ED3.3). */
    @Test
    void inserisciNelPassatoVieneRifiutata() {
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", LocalDate.now().minusDays( 1 ), 10, 12 ) ) );
    }

    /** @brief Un'aula non agibile non si può prenotare (FI1.9). */
    @Test
    void inserisciInAulaNonAgibileVieneRifiutata() {
        assertThrows( DatiNonValidiException.class,
                () -> servizio.inserisci( pren( "C3", "v.zampoli@unisa.it", giorno, 10, 12 ) ) );
    }

    /** @brief elenca ordina per data e ora di inizio (FI3.7). */
    @Test
    void elencaOrdinaPerDataEOra() throws Exception {
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno.plusDays( 1 ), 9, 10 ) );
        servizio.inserisci( pren( "A1", "v.zampoli@unisa.it", giorno, 14, 15 ) );
        servizio.inserisci( pren( "B2", "m.rossi@unisa.it", giorno, 9, 10 ) );

        List<Prenotazione> elenco = servizio.elenca( null, null );

        assertEquals( LocalTime.of( 9, 0 ), elenco.get( 0 ).getInizio() );
        assertEquals( giorno, elenco.get( 0 ).getData() );
        assertEquals( LocalTime.of( 14, 0 ), elenco.get( 1 ).getInizio() );
        assertEquals( giorno.plusDays( 1 ), elenco.get( 2 ).getData() );
    }
}