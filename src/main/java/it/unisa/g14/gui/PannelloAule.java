package it.unisa.g14.gui;

import it.unisa.g14.modello.Aula;
import it.unisa.g14.servizi.ServizioAule;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * @brief Controller del pannello di gestione delle aule.
 * @author Antonio Toriello
 */
public class PannelloAule {

    @FXML private TextField campoRicerca;
    @FXML private TextField campoCapienzaMin;
    @FXML private TableView<Aula> tabellaAule;
    @FXML private TableColumn<Aula, String> colCodice;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, Integer> colPiano;
    @FXML private TableColumn<Aula, Integer> colCapienza;
    @FXML private TableColumn<Aula, String> colAgibile;

    @FXML private TextField campoCodice;
    @FXML private TextField campoNome;
    @FXML private TextField campoEdificio;
    @FXML private TextField campoPiano;
    @FXML private TextField campoCapienza;
    @FXML private CheckBox checkNonAgibile;

    private ServizioAule servizioAule;

    /**
     * @brief Chiamato da JavaFX dopo il caricamento dell'FXML: prepara le colonne della tabella delle aule.
     */
    @FXML
    public void initialize() {
        // TODO: collegare le colonne con PropertyValueFactory e il listener di selezione riga
    }

    /**
     * @brief Collega il pannello al servizio delle aule e aggiorna la tabella.
     * @param servizioAule il servizio usato per leggere e modificare le aule
     */
    public void setServizio(ServizioAule servizioAule) {
        this.servizioAule = servizioAule;
        aggiornaTabella();
    }

    private void aggiornaTabella() {
        // TODO: caricare le aule da servizioAule dentro tabellaAule
    }

    @FXML
    private void onCerca() {
        // TODO: filtrare le aule per testo e capienza minima
    }

    @FXML
    private void onMostraTutte() {
        campoRicerca.clear();
        campoCapienzaMin.clear();
        aggiornaTabella();
    }

    @FXML
    private void onInserisci() {
        // TODO: leggere i campi e chiamare servizioAule per inserire una nuova aula
    }

    @FXML
    private void onModifica() {
        // TODO: modificare l'aula selezionata tramite servizioAule
    }

    @FXML
    private void onPulisci() {
        campoCodice.clear();
        campoCodice.setDisable(false);
        campoNome.clear();
        campoEdificio.clear();
        campoPiano.clear();
        campoCapienza.clear();
        checkNonAgibile.setSelected(false);
        tabellaAule.getSelectionModel().clearSelection();
    }

    @FXML
    private void onCancella() {
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Seleziona prima un'aula dalla tabella.");
            return;
        }
        // TODO: chiedere conferma e cancellare tramite servizioAule
    }

    private void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}