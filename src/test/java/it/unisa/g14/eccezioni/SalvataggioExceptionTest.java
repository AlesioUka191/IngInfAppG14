package it.unisa.g14.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test di SalvataggioException: messaggio per l'utente ed eccezione controllata.
 * @author Alesio Uka
 */
class SalvataggioExceptionTest {

    /** @brief Il messaggio passato al costruttore si legge con getMessage(). */
    @Test
    void conservaIlMessaggio() {
        SalvataggioException e = assertThrows( SalvataggioException.class, () -> {
            throw new SalvataggioException( "Salvataggio non riuscito: nessuna modifica fatta" );
        } );

        assertEquals( "Salvataggio non riuscito: nessuna modifica fatta", e.getMessage() );
    }

    /** @brief È un'eccezione controllata: chi chiama il metodo deve gestirla. */
    @Test
    void eUnEccezioneControllata() {
        assertTrue( Exception.class.isAssignableFrom( SalvataggioException.class ) );
        assertFalse( RuntimeException.class.isAssignableFrom( SalvataggioException.class ) );
    }
}