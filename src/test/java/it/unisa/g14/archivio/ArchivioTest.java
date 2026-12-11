package it.unisa.g14.archivio;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di Archivio: liste iniziali e ricercha per chiave (A10).
 * @author Alesio Uka
 */
class ArchivioTest {

    /** Archivio di prova, richiesto prima di ogni test */
    private Archivio archivio;

    /** Aula presente nell'archivio di prova. */
    private Aula aula;

    /** Docente presente nell'archivio di prova. */
    private Docente docente;

    /** Prenotazione presente nell'archivio di prova */
    private Prenotazione prenotazione;

    /** @brief Prima di ogni testo crea un archivio con un'aula, un docente e una prenotazione */
    @BeforeEach
    void preparaArchivio() {
        archivio = new Archivio();
        aula = new Aula( "A1", "Aula Magna", "F3", 0, 200 );
        docente = new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" );
        prenotazione = new Prenotazione( "A1", "v.zampoli@unisa.it", TipoAttivita.LEZIONE,
                "Analisi 2", LocalDate.now().plusDays( 7 ),
                LocalTime.of( 9, 0 ), LocalTime.of( 11, 0 ) );
        archivio.aggiungiAula( aula );
        archivio.aggiungiDocente( docente );
        archivio.aggiungiPrenotazione( prenotazione );
    }

    /** @brief Un archivio nuovo ha le tre liste vuote, non null */
    @Test
    void nuovoArchivioHaListeVuote() {
        Archivio nuovo = new Archivio();

        assertNotNull( nuovo.getAule() );
        assertNotNull( nuovo.getDocenti() );
        assertNotNull( nuovo.getPrenotazioni() );
        assertTrue( nuovo.getAule().isEmpty() );
        assertTrue( nuovo.getDocenti().isEmpty() );
        assertTrue( nuovo.getPrenotazioni().isEmpty() );
    }

    /** @brief I getter restituiscono una copia: modificarla non cambia l'archivio (information hiding). */
    @Test
    void iGetterRestituisconoUnaCopia() {
        archivio.getAule().add( new Aula( "B2", "Aula B2", "F2", 1, 50 ) );
        archivio.getDocenti().clear();
        archivio.getPrenotazioni().clear();

        assertEquals( 1, archivio.getAule().size() );
        assertEquals( 1, archivio.getDocenti().size() );
        assertEquals( 1, archivio.getPrenotazioni().size() );
    }

    /** @brief aggiungi... e rimuovi... cambiano davvero l'archivio. */
    @Test
    void aggiungiERimuoviModificanoLArchivio() {
        Aula b2 = new Aula( "B2", "Aula B2", "F2", 1, 50 );

        archivio.aggiungiAula( b2 );
        assertEquals( 2, archivio.getAule().size() );

        archivio.rimuoviAula( b2 );
        archivio.rimuoviDocente( docente );
        archivio.rimuoviPrenotazione( prenotazione );
        assertEquals( 1, archivio.getAule().size() );
        assertTrue( archivio.getDocenti().isEmpty() );
        assertTrue( archivio.getPrenotazioni().isEmpty() );
    }

    /** @brief trovaAula non distingue maiuscole e minuscole (A10). */
    @Test
    void trovaAulaIgnoraLeMaiuscole() {
        assertSame( aula, archivio.trovaAula( "A1" ) );
        assertSame( aula, archivio.trovaAula( "a1" ) );
    }

    /** @brief trovaAula restituisce null se l'aula non esiste o se il codice è null. */
    @Test
    void trovaAulaInesistenteONullDaNull() {
        assertNull( archivio.trovaAula( "Z9" ) );
        assertNull( archivio.trovaAula( null ) );
    }

    /** @brief trovaDocente non distingue maiuscole e minuscole (A10). */
    @Test
    void trovaDocenteIgnoraLeMaiuscole() {
        assertSame( docente, archivio.trovaDocente( "v.zampoli@unisa.it" ) );
        assertSame( docente, archivio.trovaDocente( "V.Zampoli@UNISA.it" ) );
    }

    /** @brief trovaAula restituisce null se il docente non esiste o se l'e-mail è null. */
    @Test
    void trovaDocenteInesistenteONullDaNull() {
        assertNull( archivio.trovaDocente( "nessuno@unisa.it" ) );
        assertNull( archivio.trovaDocente( null ) );
    }

    /** @brief trovaPrenotazione trova la prenotazione con l'id indicato. */
    @Test
    void trovaPrenotazioneTrovaPerId() {
        assertSame( prenotazione, archivio.trovaPrenotazione( prenotazione.getId() ) );
    }

    /** @brief trovaPrenotazione restituisce null se l'id non esiste o è null. */
    @Test
    void trovaPrenotazioneInesistenteONullDaNull(){
        assertNull( archivio.trovaPrenotazione( "id-che-non-esiste" ) );
        assertNull( archivio.trovaPrenotazione( null ) );
    }
}
