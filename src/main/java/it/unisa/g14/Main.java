// Main.java
package it.unisa.g14;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
/**
 * @brief Avvia l'applicazione.
 * @author Alesio Uka
 */
public class Main extends Application {
    /**
     * @brief Apre la finestra principale caricando FinestraPrincipale.fxml.
     * @param stage la finestra principale fornita da JavaFX
     * @throws Exception se il file FXML non si trova o non si riesce a caricare
     */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/it/unisa/g14/gui/FinestraPrincipale.fxml"));
        stage.setScene(new Scene(loader.load(), 1000, 650));
        stage.setTitle("Prenotazione Aule");
        stage.show();
    }
    /**
     * @brief Punto di ingresso del programma: avvia JavaFX.
     * @param args gli argomenti da riga di comando (non usati)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
