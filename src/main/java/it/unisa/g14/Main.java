// Main.java
package it.unisa.g14;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
/** @brief Avvia l'applicazione. */
public class Main extends Application {
    /** @brief Apre la finestra principale. */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/it/unisa/g14/gui/FinestraPrincipale.fxml"));
        stage.setScene(new Scene(loader.load(), 1000, 650));
        stage.setTitle("Prenotazione Aule");
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
