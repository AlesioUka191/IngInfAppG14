package it.unisa.g14.modello;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test di TipoAttivita: i cinque tipi previsti dall'SRS (ED3.1).
 * @author Alesio Uka
 */
class TipoAttivitaTest {

    /** @brief Ci sono esattamente i cinque tipi dell'SRS, in quest'ordine. */
    @Test
    void ciSonoICinqueTipi() {
        TipoAttivita[] attesi = { TipoAttivita.LEZIONE, TipoAttivita.ESAME,
                TipoAttivita.SEMINARIO, TipoAttivita.LABORATORIO, TipoAttivita.ALTRO };

        assertArrayEquals( attesi, TipoAttivita.values() );
    }

    /** @brief Dal testo salvato nel file si torna al tipo; un tipo inventato è rifiutato. */
    @Test
    void valueOfConverteIlTesto() {
        assertEquals( TipoAttivita.ESAME, TipoAttivita.valueOf( "ESAME" ) );
        assertThrows( IllegalArgumentException.class, () -> TipoAttivita.valueOf( "GITA" ) );
    }
}