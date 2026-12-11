package it.unisa.g14.gui;

import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.servizi.ServizioDocenti;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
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
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colCognome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCognome()));

        // selezionando una riga, i suoi dati vanno nei campi; l'e-mail non si modifica
        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, docente) -> {
            if (docente == null) {
                return;
            }
            campoEmail.setText(docente.getEmail());
            campoEmail.setDisable(true);
            campoNome.setText(docente.getNome());
            campoCognome.setText(docente.getCognome());
        });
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
        if (servizioDocenti == null) {
            return;
        }
        tabellaDocenti.getItems().setAll(servizioDocenti.elenco());
    }

    @FXML
    private void onCerca() {
        if (servizioDocenti == null) {
            return;
        }
        tabellaDocenti.getItems().setAll(servizioDocenti.cerca(campoRicerca.getText()));
    }

    @FXML
    private void onMostraTutti() {
        campoRicerca.clear();
        aggiornaTabella();
    }

    @FXML
    private void onInserisci() {
        if (servizioDocenti == null) {
            return;
        }
        try {
            servizioDocenti.inserisci(leggiCampi());
            aggiornaTabella();
            onPulisci();
        } catch (DatiNonValidiException | SalvataggioException e) {
            mostraErrore(e.getMessage());
        }
    }

    @FXML
    private void onModifica() {
        if (servizioDocenti == null) {
            return;
        }
        if (tabellaDocenti.getSelectionModel().getSelectedItem() == null) {
            mostraErrore("Seleziona prima un docente dalla tabella.");
            return;
        }
        try {
            servizioDocenti.modifica(leggiCampi());
            aggiornaTabella();
            onPulisci();
        } catch (DatiNonValidiException | SalvataggioException e) {
            mostraErrore(e.getMessage());
        }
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
        if (!chiediConferma("Cancellare il docente " + selezionato.getNome() + " "
                + selezionato.getCognome() + "?")) {
            return;
        }
        try {
            servizioDocenti.cancella(selezionato.getEmail());
            aggiornaTabella();
            onPulisci();
        } catch (SalvataggioException e) {
            mostraErrore(e.getMessage());
        }
    }

    private Docente leggiCampi() {
        return new Docente(campoEmail.getText().trim(), campoNome.getText().trim(),
                campoCognome.getText().trim());
    }

    private boolean chiediConferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, messaggio, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == ButtonType.YES;
    }

    private void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
