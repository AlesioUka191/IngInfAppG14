package it.unisa.g14.modello;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test di Docente: costruttori e metodi get/set (ED2.1).
 * @author Alesio Uka
 */
public class DocenteTest {
    /** @brief Il costruttore salva e-mail, nome e cognome. */
    @Test
    void costruttoreImpostaICampi() {
        Docente d = new Docente( "v.zampoli@unisa.it", "Vittorio", "Zampoli" );

        assertEquals( "v.zampoli@unisa.it", d.getEmail() );
        assertEquals( "Vittorio", d.getNome() );
        assertEquals( "Zampoli", d.getCognome() );
    }

    /** @brief I metodi set cambiano nome e cognome, l'e-mail resta la stessa. */
    @Test
    void setterCambianoNomeECognome() {
        Docente d = new Docente("v.zampoli@unisa.it", "Vittorio", "Zampoli");

        d.setNome( "Vito" );
        d.setCognome( "Vecchio" );

        assertEquals( "v.zampoli@unisa.it", d.getEmail() );
        assertEquals( "Vito", d.getNome() );
        assertEquals( "Vecchio", d.getCognome() );
    }

    /** @brief Il costruttore vuoto (Jackson) crea una docente senza dati */
    @Test
    void costruttoreVuotoCreaDocenteSenzaDati() {
        Docente d = new Docente();

        assertNull( d.getEmail() );
        assertNull( d.getNome() );
        assertNull( d.getCognome() );
    }
}
