package it.unisa.g14.gui;

import it.unisa.g14.modello.Docente;
import it.unisa.g14.servizi.ServizioDocenti;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * @brief Controller del pannello di gestione dei docenti.
 * @author Antonio Toriello
 */
public class PannelloDocenti {

    @FXML private TextField campoRicerca;
    @FXML private TableView<Docente> tabellaDocenti;
    @FXML private TableColumn<Docente, String> colEmail;
    @FXML private TableColumn<Docente, String> colNome;
    @FXML private TableColumn<Docente, String> colCognome;

    @FXML private TextField campoEmail;
    @FXML private TextField campoNome;
    @FXML private TextField campoCognome;

    private ServizioDocenti servizioDocenti;

    /**
     * @brief Chiamato da JavaFX dopo il caricamento dell'FXML: prepara le colonne della tabella dei docenti.
     */
    @FXML
    public void initialize() {
        // TODO: collegare le colonne con PropertyValueFactory e disabilitare campoEmail alla selezione
    }

    /**
     * @brief Collega il pannello al servizio dei docenti e aggiorna la tabella.
     * @param servizioDocenti il servizio usato per leggere e modificare i docenti
     */
    public void setServizio(ServizioDocenti servizioDocenti) {
        this.servizioDocenti = servizioDocenti;
        aggiornaTabella();
    }

    private void aggiornaTabella() {
        // TODO: caricare i docenti da servizioDocenti dentro tabellaDocenti
    }

    @FXML
    private void onCerca() {
        // TODO: filtrare i docenti per cognome o e-mail
    }

    @FXML
    private void onMostraTutti() {
        campoRicerca.clear();
        aggiornaTabella();
    }

    @FXML
    private void onInserisci() {
        // TODO: inserire un nuovo docente tramite servizioDocenti
    }

    @FXML
    private void onModifica() {
        // TODO: aggiornare nome/cognome del docente selezionato tramite servizioDocenti
    }

    @FXML
    private void onPulisci() {
        campoEmail.clear();
        campoEmail.setDisable(false);
        campoNome.clear();
        campoCognome.clear();
        tabellaDocenti.getSelectionModel().clearSelection();
    }

    @FXML
    private void onCancella() {
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraErrore("Seleziona prima un docente dalla tabella.");
            return;
        }
        // TODO: chiedere conferma e cancellare tramite servizioDocenti
    }

    private void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}