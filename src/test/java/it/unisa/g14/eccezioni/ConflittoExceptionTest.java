package it.unisa.g14.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test di ConflittoException: messaggio per l'utente ed eccezione controllata.
 * @author Alesio Uka
 */
class ConflittoExceptionTest {

    /** @brief Il messaggio passato al costruttore si legge con getMessage(). */
    @Test
    void conservaIlMessaggio() {
        ConflittoException e = assertThrows( ConflittoException.class, () -> {
            throw new ConflittoException( "Aula A1 già occupata dalle 09:00 alle 11:00" );
        } );

        assertEquals( "Aula A1 già occupata dalle 09:00 alle 11:00", e.getMessage() );
    }

    /** @brief È un'eccezione controllata: chi chiama il metodo deve gestirla. */
    @Test
    void eUnEccezioneControllata() {
        assertTrue( Exception.class.isAssignableFrom( ConflittoException.class ) );
        assertFalse( RuntimeException.class.isAssignableFrom( ConflittoException.class ) );
    }
}