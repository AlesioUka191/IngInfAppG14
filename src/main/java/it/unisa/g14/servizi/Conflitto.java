package it.unisa.g14.servizi;

import it.unisa.g14.modello.Prenotazione;

/**
 * @brief Risultato di un controllo di sovrapposizione: cosa e' occupato e da quale prenotazione (UC3.3).
 *
 * ControlloSovrapposizioni.verifica restituisce un Conflitto quando trova una
 * sovrapposizione, oppure null quando non ce ne sono. ServizioPrenotazioni usa
 * questi dati per scrivere il messaggio della ConflittoException: per esempio
 * "l'aula e' occupata" oppure "il docente e' occupato" (FI3.3, FI3.4).
 *
 * La classe e' immutabile: i campi sono final e non ci sono setter.
 * @author Alessandro Ruocco
 */
public class Conflitto {

    /** true se il conflitto riguarda l'aula, false se riguarda il docente. */
    private final boolean sullAula;
    /** La prenotazione gia' salvata con cui c'e' la sovrapposizione. */
    private final Prenotazione prenotazione;

    /**
     * @brief Crea il risultato di un controllo che ha trovato un conflitto.
     *
     * @param sullAula true se e' occupata l'aula, false se e' occupato il docente
     * @param p        la prenotazione esistente che si sovrappone
     */
    public Conflitto(boolean sullAula, Prenotazione p) {
        this.sullAula = sullAula;
        this.prenotazione = p;
    }

    /**
     * @brief Dice se il conflitto riguarda l'aula o il docente.
     * @return true se e' occupata l'aula, false se e' occupato il docente
     */
    public boolean isSullAula() {
        return sullAula;
    }

    /**
     * @brief Restituisce la prenotazione gia' salvata che si sovrappone.
     * @return la prenotazione in conflitto
     */
    public Prenotazione getPrenotazione() {
        return prenotazione;
    }
}
