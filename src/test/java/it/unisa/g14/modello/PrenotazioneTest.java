package it.unisa.g14.modello;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di prenotazione: campi, identificativo, serie e cambio aula.
 * @author Alesio Uka
 */
public class PrenotazioneTest {
    /** Data usata in tutti i test: sempre nel futuro, così i test non scadono. */
    private final LocalDate data = LocalDate.now().plusDays( 7 );

    /** @brief Crea la prenotazione usata nei test. */
    private Prenotazione nuova() {
        return new Prenotazione( "A1", "v.zampoli@unisa.it", TipoAttivita.ESAME,
                "Analisi 2", data, LocalTime.of( 9, 0 ), LocalTime.of( 11, 0 ) );
    }

    /** @brief Il costruttore salva tutti i campi; una prenotazione nuova non è in una serie. */
    @Test
    void costruttoreImpostaICampi() {
        Prenotazione p = nuova();

        assertEquals( "A1", p.getCodiceAula() );
        assertEquals( "v.zampoli@unisa.it", p.getEmailDocente() );
        assertEquals( TipoAttivita.ESAME, p.getTipo() );
        assertEquals( "Analisi 2", p.getNomeAttivita() );
        assertEquals( data, p.getData() );
        assertEquals( LocalTime.of( 9, 0 ), p.getInizio() );
        assertEquals( LocalTime.of( 11, 0 ), p.getFine() );
        assertNull( p.getIdSerie() );
    }

    /** @brief Ogni prenotazione riceve un id proprio, diverso da quello delle altre. */
    @Test
    void ogniPrenotazioneHaUnIdDiverso() {
        Prenotazione p = nuova();
        Prenotazione q = nuova();

        assertNotNull( p.getId() );
        assertFalse( p.getId().isBlank() );
        assertNotEquals( p.getId(), q.getId() );
    }

    /** @brief setCodiceAula cambia solo l'aula: id, data e orari restano uguali (UC3.8). */
    @Test
    void setCodiceAulaCambiaSoloLAula() {
        Prenotazione p = nuova();
        String id = p.getId();

        p.setCodiceAula( "B2" );

        assertEquals( "B2", p.getCodiceAula() );
        assertEquals( id, p.getId() );
        assertEquals( data, p.getData() );
        assertEquals( LocalTime.of( 9, 0 ), p.getInizio() );
    }

    /** @brief setIdSerie mette la prenotazione in una serie (ED3.5). */
    @Test
    void setIdSerieAssegnaLaSerie() {
        Prenotazione p = nuova();

        p.setIdSerie( "serie-1" );

        assertEquals( "serie-1", p.getIdSerie() );
    }

    /** @brief Il costruttore vuoto (usato da Jackson) non genera l'id: lo legge dal file. */
    @Test
    void costruttoreVuotoNonGeneraId() {
        Prenotazione p = new Prenotazione();

        assertNull( p.getId() );
        assertNull( p.getCodiceAula() );
    }
}
