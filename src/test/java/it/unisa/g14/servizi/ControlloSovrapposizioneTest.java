package it.unisa.g14.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di ControlloSovrapposizioni: regola inizioA < fineB e inizioB < fineA, prima l'aula poi il docente (FI3.3, FI3.4).
 * @author Alesio Uka
 */
@Disabled( "Da attivare quando ControlloSovrapposizioni.verifica è implementato" )
class ControlloSovrapposizioniTest {

    /** Giorno usato nei test: sempre nel futuro. */
    private final LocalDate giorno = LocalDate.now().plusDays( 7 );

    /** Archivio con una prenotazione già presente. */
    private Archivio archivio;

    /** Oggetto da testare. */
    private ControlloSovrapposizioni controllo;

    /** Prenotazione già presente: aula A1, docente Zampoli, dalle 10 alle 12. */
    private Prenotazione esistente;

    /** @brief Crea una prenotazione con ore intere. */
    private Prenotazione pren( String aula, String email, LocalDate data, int da, int a ) {
        return new Prenotazione( aula, email, TipoAttivita.LEZIONE, "Prova",
                data, LocalTime.of( da, 0 ), LocalTime.of( a, 0 ) );
    }

    /** @brief Prima di ogni test mette in archivio la prenotazione A1, 10-12. */
    @BeforeEach
    void prepara() {
        archivio = new Archivio();
        esistente = pren( "A1", "v.zampoli@unisa.it", giorno, 10, 12 );
        archivio.getPrenotazioni().add( esistente );
        controllo = new ControlloSovrapposizioni( archivio );
    }

    /** @brief Stessa aula, orari accavallati: conflitto sull'aula. */
    @Test
    void stessaAulaOrariAccavallatiConflittoSullAula() {
        Conflitto c = controllo.verifica( pren( "A1", "m.rossi@unisa.it", giorno, 11, 13 ), false );

        assertNotNull( c );
        assertTrue( c.isSullAula() );
        assertSame( esistente, c.getPrenotazione() );
    }

    /** @brief 10-12 e 12-14 (o 8-10) si toccano ma non si sovrappongono. */
    @Test
    void fasceAttaccateNonSonoInConflitto() {
        assertNull( controllo.verifica( pren( "A1", "m.rossi@unisa.it", giorno, 12, 14 ), false ) );
        assertNull( controllo.verifica( pren( "A1", "m.rossi@unisa.it", giorno, 8, 10 ), false ) );
    }

    /** @brief Una fascia che contiene l'altra è in conflitto. */
    @Test
    void fasciaCheContieneLAltraEInConflitto() {
        assertNotNull( controllo.verifica( pren( "A1", "m.rossi@unisa.it", giorno, 9, 13 ), false ) );
    }

    /** @brief Stessi orari ma giorno diverso: nessun conflitto. */
    @Test
    void giornoDiversoNessunConflitto() {
        assertNull( controllo.verifica( pren( "A1", "m.rossi@unisa.it", giorno.plusDays( 1 ), 10, 12 ), false ) );
    }

    /** @brief Stesso docente in un'altra aula: conflitto sul docente. */
    @Test
    void stessoDocenteAltraAulaConflittoSulDocente() {
        Conflitto c = controllo.verifica( pren( "B2", "v.zampoli@unisa.it", giorno, 11, 13 ), false );

        assertNotNull( c );
        assertFalse( c.isSullAula() );
    }

    /** @brief Con soloAula = true il docente non conta (cambio aula, UC3.8). */
    @Test
    void conSoloAulaIlDocenteNonConta() {
        assertNull( controllo.verifica( pren( "B2", "v.zampoli@unisa.it", giorno, 11, 13 ), true ) );
    }

    /** @brief Una prenotazione non è in conflitto con se stessa. */
    @Test
    void unaPrenotazioneNonConfliggeConSeStessa() {
        assertNull( controllo.verifica( esistente, false ) );
    }

    /** @brief Se aula e docente sono entrambi occupati, prevale il conflitto sull'aula. */
    @Test
    void primaSiControllaLAula() {
        Conflitto c = controllo.verifica( pren( "A1", "v.zampoli@unisa.it", giorno, 11, 13 ), false );

        assertTrue( c.isSullAula() );
    }
}