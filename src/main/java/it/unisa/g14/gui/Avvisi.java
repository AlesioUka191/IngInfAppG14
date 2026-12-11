package it.unisa.g14.gui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * @brief Finestre di dialogo usate da tutti i pannelli: errore, informazione e conferma.
 *
 * Prima ogni pannello aveva una copia uguale di questi metodi; ora stanno qui una
 * volta sola. Sono static perche' non usano attributi: i pannelli li importano con
 * "import static it.unisa.g14.gui.Avvisi.*;" e li chiamano per nome.
 * @author Antonio Toriello
 */
public class Avvisi {

    /**
     * @brief Mostra un messaggio di errore e aspetta che l'utente lo chiuda.
     * @param messaggio il testo da mostrare
     */
    public static void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * @brief Mostra un messaggio informativo e aspetta che l'utente lo chiuda.
     * @param messaggio il testo da mostrare
     */
    public static void mostraInfo(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * @brief Chiede una conferma con i pulsanti Sì e No.
     * @param messaggio la domanda da fare
     * @return true solo se l'utente ha premuto Sì
     */
    public static boolean chiediConferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, messaggio, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.showAndWait();
        // getResult() è il pulsante premuto (null se la finestra è stata chiusa)
        return alert.getResult() == ButtonType.YES;
    }
}
