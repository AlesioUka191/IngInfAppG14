package it.unisa.g14.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di Conflitto: dice se il conflitto è sull'aula o sul docente, e con quale prenotazione.
 * @author Alesio Uka
 */
class ConflittoTest {

    /** @brief Crea la prenotazione già esistente con cui c'è il conflitto. */
    private Prenotazione esistente() {
        return new Prenotazione( "A1", "v.zampoli@unisa.it", TipoAttivita.LEZIONE,
                "Analisi 2", LocalDate.now().plusDays( 7 ), LocalTime.of( 9, 0 ), LocalTime.of( 11, 0 ) );
    }

    /** @brief Un conflitto sull'aula restituisce true e la prenotazione occupante (FI3.3). */
    @Test
    void conflittoSullAula() {
        Prenotazione p = esistente();

        Conflitto c = new Conflitto( true, p );

        assertTrue( c.isSullAula() );
        assertSame( p, c.getPrenotazione() );
    }

    /** @brief Un conflitto sul docente restituisce false e la prenotazione occupante (FI3.4). */
    @Test
    void conflittoSulDocente() {
        Prenotazione p = esistente();

        Conflitto c = new Conflitto( false, p );

        assertFalse( c.isSullAula() );
        assertSame( p, c.getPrenotazione() );
    }
}