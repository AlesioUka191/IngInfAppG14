package it.unisa.g14.archivio;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test di ArchivioFile: caricamento, salvataggio, copia .bak e file danneggiato (NF1.1-NF1.6).
 * @author Alesio Uka
 */
class ArchivioFileTest {

    /** Cartella vuota creata da JUnit per ogni test e cancellata alla fine. */
    @TempDir
    Path cartella;

    /** @brief Crea un archivio con un'aula, un docente e una prenotazione. */
    private Archivio archivioDiProva() {
        Archivio a = new Archivio();
        a.aggiungiAula( new Aula( "A1", "Aula Magna", "F3", 0, 200 ) );
        a.aggiungiDocente( new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" ) );
        a.aggiungiPrenotazione( new Prenotazione( "A1", "v.zampoli@unisa.it", TipoAttivita.LEZIONE,
                "Analisi 2", LocalDate.now().plusDays( 7 ),
                LocalTime.of( 9, 0 ), LocalTime.of( 11, 0 ) ) );
        return a;
    }

    /** @brief File assente: si parte con un archivio vuoto, senza errori (NF1.4). */
    @Test
    void fileAssenteDaArchivioVuoto() {
        ArchivioFile file = new ArchivioFile( cartella.resolve( "archivio.json" ) );

        Archivio a = file.carica();

        assertTrue( a.getAule().isEmpty() );
        assertTrue( a.getDocenti().isEmpty() );
        assertTrue( a.getPrenotazioni().isEmpty() );
        assertFalse( file.fileEraDanneggiato() );
    }

    /** @brief Salvare e ricaricare restituisce gli stessi dati (NF1.2, NF1.3). */
    @Test
    void salvaECaricaRestituisconoGliStessiDati() throws IOException {
        ArchivioFile file = new ArchivioFile( cartella.resolve( "archivio.json" ) );
        Archivio originale = archivioDiProva();
        originale.getAule().get( 0 ).setAgibile( false );

        file.salva( originale );
        Archivio letto = file.carica();

        assertEquals( 1, letto.getAule().size() );
        Aula aula = letto.getAule().get( 0 );
        assertEquals( "A1", aula.getCodice() );
        assertEquals( "Aula Magna", aula.getNome() );
        assertEquals( 200, aula.getCapienza() );
        assertFalse( aula.isAgibile() );

        assertEquals( "Zampoli", letto.getDocenti().get( 0 ).getCognome() );

        Prenotazione p = letto.getPrenotazioni().get( 0 );
        Prenotazione q = originale.getPrenotazioni().get( 0 );
        assertEquals( q.getId(), p.getId() );
        assertEquals( q.getData(), p.getData() );
        assertEquals( LocalTime.of( 9, 0 ), p.getInizio() );
    }

    /** @brief Nel file JSON la lista delle aule si chiama "aule". */
    @Test
    void nelFileLaChiaveEAule() throws IOException {
        Path percorso = cartella.resolve( "archivio.json" );
        new ArchivioFile( percorso ).salva( archivioDiProva() );

        String testo = Files.readString( percorso );

        assertTrue( testo.contains( "\"aule\"" ) );
        assertFalse( testo.contains( "\"aula\"" ) );
    }

    /** @brief File rotto: viene rinominato in archivio.danneggiato e si parte vuoti (NF1.5). */
    @Test
    void fileRottoVieneRinominato() throws IOException {
        Path percorso = cartella.resolve( "archivio.json" );
        Files.writeString( percorso, "ciao" );
        ArchivioFile file = new ArchivioFile( percorso );

        Archivio a = file.carica();

        assertTrue( file.fileEraDanneggiato() );
        assertTrue( a.getAule().isEmpty() );
        assertFalse( Files.exists( percorso ) );
        assertTrue( Files.exists( cartella.resolve( "archivio.danneggiato" ) ) );
        assertEquals( "ciao", Files.readString( cartella.resolve( "archivio.danneggiato" ) ) );
    }

    /** @brief Al primo salvataggio non c'è niente da copiare, quindi niente .bak. */
    @Test
    void primoSalvataggioNonCreaBak() throws IOException {
        new ArchivioFile( cartella.resolve( "archivio.json" ) ).salva( archivioDiProva() );

        assertFalse( Files.exists( cartella.resolve( "archivio.json.bak" ) ) );
    }

    /** @brief Dal secondo salvataggio il file precedente viene copiato in .bak (NF1.6). */
    @Test
    void secondoSalvataggioCreaBak() throws IOException {
        Path percorso = cartella.resolve( "archivio.json" );
        ArchivioFile file = new ArchivioFile( percorso );
        file.salva( new Archivio() );
        String primaVersione = Files.readString( percorso );

        file.salva( archivioDiProva() );

        Path bak = cartella.resolve( "archivio.json.bak" );
        assertTrue( Files.exists( bak ) );
        assertEquals( primaVersione, Files.readString( bak ) );
    }

    /** @brief Se la cartella del file non esiste, salva la crea. */
    @Test
    void salvaCreaLaCartellaSeManca() throws IOException {
        Path percorso = cartella.resolve( "dati" ).resolve( "archivio.json" );

        new ArchivioFile( percorso ).salva( new Archivio() );

        assertTrue( Files.exists( percorso ) );
    }

    /** @brief Se il salvataggio è impossibile, salva lancia IOException. */
    @Test
    void salvataggioImpossibileLanciaIOException() throws IOException {
        Path fileAlPostoDellaCartella = cartella.resolve( "nonUnaCartella" );
        Files.writeString( fileAlPostoDellaCartella, "x" );
        ArchivioFile file = new ArchivioFile( fileAlPostoDellaCartella.resolve( "archivio.json" ) );

        assertThrows( IOException.class, () -> file.salva( new Archivio() ) );
    }

    /** @brief Primo avvio con le aule del campus: senza file si parte dalle aule di Fisciano. */
    @Test
    void fileAssenteConRisorsaInizialeCaricaLeAule() {
        ArchivioFile file = new ArchivioFile( cartella.resolve( "archivio.json" ), "aule-unisa.json" );

        Archivio a = file.carica();

        assertEquals( 202, a.getAule().size() );
        assertNotNull( a.trovaAula( "B2PTE017" ) );
        assertTrue( a.getDocenti().isEmpty() );
        assertTrue( a.getPrenotazioni().isEmpty() );
        assertFalse( file.fileEraDanneggiato() );
    }

    /** @brief Se il file esiste, le aule iniziali non si usano: restano i dati del Gestore. */
    @Test
    void fileEsistenteIgnoraLaRisorsaIniziale() throws IOException {
        Path percorso = cartella.resolve( "archivio.json" );
        new ArchivioFile( percorso ).salva( archivioDiProva() );

        Archivio a = new ArchivioFile( percorso, "aule-unisa.json" ).carica();

        assertEquals( 1, a.getAule().size() );
        assertEquals( "Aula Magna", a.trovaAula( "A1" ).getNome() );
    }

    /** @brief Risorsa che non esiste: si parte con un archivio vuoto, senza errori. */
    @Test
    void risorsaInesistenteDaArchivioVuoto() {
        ArchivioFile file = new ArchivioFile( cartella.resolve( "archivio.json" ), "non-esiste.json" );

        assertTrue( file.carica().getAule().isEmpty() );
    }
}
