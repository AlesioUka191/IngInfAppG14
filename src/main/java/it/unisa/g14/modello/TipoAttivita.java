package it.unisa.g14.modello;

/**
 * @brief Tipo dell'attivita' svolta in una prenotazione (ED3.1).
 *
 * I cinque valori sono quelli elencati nell'SRS v2.0.2. Un enum garantisce che
 * il tipo sia sempre uno di questi: non si puo' scrivere un tipo inventato.
 * Jackson lo salva nel file come testo, per esempio "LEZIONE".
 * @author Alessandro Ruocco
 */
public enum TipoAttivita {
    /** Lezione di un corso. */
    LEZIONE,
    /** Esame, scritto o orale. */
    ESAME,
    /** Seminario o conferenza. */
    SEMINARIO,
    /** Esercitazione di laboratorio. */
    LABORATORIO,
    /** Qualsiasi altra attivita' non elencata sopra. */
    ALTRO
}
