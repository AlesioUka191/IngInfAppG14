package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.modello.Prenotazione;

/**
 * @brief Controlla se una prenotazione si sovrappone a quelle gia' salvate (UC3.3).
 *
 * Lo usa ServizioPrenotazioni prima di salvare una prenotazione: quando inserisce
 * una prenotazione singola (UC3.1), per ogni data di una serie (UC3.2) e quando
 * cambia l'aula di una prenotazione (UC3.8).
 *
 * Due prenotazioni sono in conflitto quando si sovrappongono nel tempo e hanno
 * la stessa aula (FI3.3) oppure lo stesso docente (FI3.4).
 *
 * La classe non modifica l'archivio: lo legge e basta.
 * @author Alessandro Ruocco
 */
public class ControlloSovrapposizioni {

    /** Archivio da cui leggere le prenotazioni gia' salvate (classe di Alesio). */
    private final Archivio archivio;

    /**
     * @brief Crea il controllo collegato all'archivio delle prenotazioni.
     *
     * @param archivio l'archivio con le prenotazioni gia' salvate
     */
    public ControlloSovrapposizioni(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Cerca il primo conflitto: prima sull'aula, poi sul docente (FI3.3, FI3.4).
     *
     * Come funzionera' (da implementare entro il 14/12):
     * 1. scorre le prenotazioni salvate nell'archivio;
     * 2. salta quella con lo stesso id di p (serve nel cambio aula, UC3.8,
     *    dove p e' gia' salvata e non deve risultare in conflitto con se stessa);
     * 3. se una ha la stessa aula di p e siSovrappongono(p, altra) e' vero,
     *    restituisce new Conflitto(true, altra);
     * 4. se soloAula e' false, ripete lo stesso controllo sul docente e,
     *    se trova un conflitto, restituisce new Conflitto(false, altra);
     * 5. se non trova niente restituisce null.
     *
     * @param p        la prenotazione da controllare
     * @param soloAula true per controllare solo l'aula, come nel cambio aula (UC3.8);
     *                 false per controllare aula e docente, come nell'inserimento
     * @return il conflitto trovato, oppure null se non ce n'e'
     */
    public Conflitto verifica(Prenotazione p, boolean soloAula) {
        return null; // da implementare entro il 14/12
    }

    /**
     * @brief Dice se due prenotazioni si sovrappongono nel tempo.
     *
     * Regola: stessa data e inizio_A < fine_B e inizio_B < fine_A.
     *
     * Esempi con prenotazioni dello stesso giorno:
     * - 09:00-11:00 e 10:00-12:00: si sovrappongono (09 < 12 e 10 < 11);
     * - 09:00-11:00 e 11:00-13:00: NON si sovrappongono, perche' 11 < 11 e' falso:
     *   una finisce esattamente quando comincia l'altra;
     * - 09:00-13:00 e 10:00-11:00: si sovrappongono (una contiene l'altra).
     *
     * Non guarda aula e docente: quello lo fa verifica.
     *
     * @param a la prima prenotazione
     * @param b la seconda prenotazione
     * @return true se le due fasce orarie si sovrappongono nello stesso giorno
     */
    private boolean siSovrappongono(Prenotazione a, Prenotazione b) {
        return false; // da implementare entro il 14/12
    }
}
