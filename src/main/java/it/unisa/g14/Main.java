package it.unisa.g14;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.gui.FinestraPrincipale;
import it.unisa.g14.servizi.ControlloSovrapposizioni;
import it.unisa.g14.servizi.ServizioAule;
import it.unisa.g14.servizi.ServizioDocenti;
import it.unisa.g14.servizi.ServizioPrenotazioni;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * @brief Avvia l'applicazione
 *
 * Carica l'archivio del file, crea i servizi, li collega alla finestra
 * principale e la mostra (UC4.1).
 * @author Alesio Uka
 */
public class Main extends Application {

    /** Nome del file in cui si salvano i dati, nella cartella in cui si avvia il programma. */
    private static final String NOME_FILE = "archivio.json";

    /**
     * @brief Carica i dati, cerca i servizi e apre la finestra principale (UC4.1).
     *
     * Se il file dei dati era danneggiato, dopo l'apertura mostra un avviso (NF1.5).
     * @param stage la finestra principale fornita da JavaFX
     * @throws Exception se il file FXML non si trova o non si riesce a caricare
     */
    @Override
    public void start( Stage stage ) throws Exception {
        // 1. dati: file -> archivio in memoria (NF1.3, NF1.4, NF1.5); al primo avvio le aule del campus
        ArchivioFile file = new ArchivioFile(Path.of(NOME_FILE), "aule-unisa.json");
        Archivio archivio = file.carica();

        // 2. logica: i servizi condividono lo stesso archivio e lo stesso file
        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        ServizioAule servizioAule = new ServizioAule(archivio, file);
        ServizioDocenti servizioDocenti = new ServizioDocenti(archivio, file);
        ServizioPrenotazioni servizioPrenotazioni = new ServizioPrenotazioni(archivio, file, controllo);

        // 3. grafica: carica l'FXML e passa i servizi alla finestra
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/it/unisa/g14/gui/FinestraPrincipale.fxml")
        );
        Scene scena = new Scene(loader.load(), 1000, 650);
        FinestraPrincipale finestra = loader.getController();
        finestra.initServizi(servizioAule, servizioDocenti, servizioPrenotazioni);

        stage.setTitle("Prenotazione Aule");
        stage.setScene(scena);
        stage.show();

        // 4. avviso se il file era rotto (NF1.5)
        if (file.fileEraDanneggiato()) {
            Alert avviso = new Alert(Alert.AlertType.WARNING,
                    "Il file dei dati era danneggiato: è stato rinominato in archivio.danneggiato "
                            + "e il programma parte con un archivio vuoto.");
            avviso.setHeaderText("File dei dati danneggiato");
            avviso.showAndWait();
        }
    }

    /**
     * @brief Punto di ingresso del programma: avvia JavaFX.
     *
     * Dal .jar si parte invece da Avvio.main, che chiama questo metodo.
     * @param args gli argomenti da riga di comando (non usati)
     */
    public static void main( String[] args ) {
        launch( args );
    }
}
