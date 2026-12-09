package it.unisa.g14.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test di DatiNonValidiException: messaggio per l'utente ed eccezione controllata.
 * @author Alesio Uka
 */
class DatiNonValidiExceptionTest {

    /** @brief Il messaggio passato al costruttore si legge con getMessage(). */
    @Test
    void conservaIlMessaggio() {
        DatiNonValidiException e = assertThrows( DatiNonValidiException.class, () -> {
            throw new DatiNonValidiException( "La capienza deve essere maggiore di zero" );
        } );

        assertEquals( "La capienza deve essere maggiore di zero", e.getMessage() );
    }

    /** @brief È un'eccezione controllata: chi chiama il metodo deve gestirla. */
    @Test
    void eUnEccezioneControllata() {
        assertTrue( Exception.class.isAssignableFrom( DatiNonValidiException.class ) );
        assertFalse( RuntimeException.class.isAssignableFrom( DatiNonValidiException.class ) );
    }
}