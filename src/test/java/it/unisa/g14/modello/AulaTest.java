package it.unisa.g14.modello;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test di Aula: costruttori e metodi get/set.
 * @author Alesio Uka
 */
class AulaTest {

    /** @brief Il costruttore salva tutti i campi e rende l'aula agibile. */
    @Test
    void costruttoreImpostaICampiEAgibile() {
        Aula a = new Aula( "A1", "Aula Magna", "F3", 0, 200 );

        assertEquals( "A1", a.getCodice() );
        assertEquals( "Aula Magna", a.getNome() );
        assertEquals( "F3", a.getEdificio() );
        assertEquals( 0, a.getPiano() );
        assertEquals( 200, a.getCapienza() );
        assertTrue( a.isAgibile() );
    }

    /** @brief I metodi set cambiano i valori, il codice resta lo stesso. */
    @Test
    void setterCambianoIValori() {
        Aula a = new Aula( "A1", "Aula Magna", "F3", 0, 200 );

        a.setNome( "Grande Aula" );
        a.setEdificio( "E2" );
        a.setPiano( 1 );
        a.setCapienza( 140 );
        a.setAgibile( false );

        assertEquals( "A1", a.getCodice() );
        assertEquals( "Grande Aula", a.getNome() );
        assertEquals( "E2", a.getEdificio() );
        assertEquals( 1, a.getPiano() );
        assertEquals( 140, a.getCapienza() );
        assertFalse( a.isAgibile() );
    }

    /** @brief Il costruttore vuoto (usato da Jackson) crea un'aula senza dati. */
    @Test
    void costruttoreVuotoCreaAulaSenzaDati() {
        Aula a = new Aula();

        assertNull( a.getCodice() );
        assertNull( a.getNome() );
        assertEquals( 0, a.getCapienza() );
    }
}
