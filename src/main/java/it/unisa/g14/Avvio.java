package it.unisa.g14;

/**
 * @brief Punto di avvio del file .jar.
 *
 * Il .jar non puo' partire direttamente da Main: Main estende Application e, se e'
 * la classe principale del .jar, Java si ferma con "JavaFX runtime components are
 * missing". Questa classe non estende Application, quindi Java la avvia senza
 * controlli e lei passa subito la mano a Main.main.
 * @author Alesio Uka
 */
public class Avvio {

    /**
     * @brief Avvia il programma chiamando Main.main.
     * @param args gli argomenti da riga di comando (non usati)
     */
    public static void main( String[] args ) {
        Main.main( args );
    }
}
