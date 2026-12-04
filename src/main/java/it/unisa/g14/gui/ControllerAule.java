package it.unisa.g14.gui;

import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.servizi.ServizioAule;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ControllerAule {

    @FXML private TextField txtRicerca;
    @FXML private TextField txtCapienzaMin;

    @FXML private TextField txtCodice;
    @FXML private TextField txtNome;
    @FXML private TextField txtEdificio;
    @FXML private TextField txtPiano;
    @FXML private TextField txtCapienza;
    @FXML private CheckBox chkAgibile;

    @FXML private TableView<Aula> tabellaAule;
    @FXML private TableColumn<Aula, String> colCodice;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, Integer> colPiano;
    @FXML private TableColumn<Aula, Integer> colCapienza;
    @FXML private TableColumn<Aula, String> colAgibile;

    private ServizioAule servizioAule;
    private final ObservableList<Aula> datiTabella = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        colAgibile.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isAgibile() ? "Sì" : "No"));

        tabellaAule.setItems(datiTabella);

        // Popola i campi quando si seleziona una riga nella tabella
        tabellaAule.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, selezionata) -> {
            if (selezionata != null) {
                txtCodice.setText(selezionata.getCodice());
                txtCodice.setDisable(true); // Il codice univoco non è modificabile
                txtNome.setText(selezionata.getNome());
                txtEdificio.setText(selezionata.getEdificio());
                txtPiano.setText(String.valueOf(selezionata.getPiano()));
                txtCapienza.setText(String.valueOf(selezionata.getCapienza()));
                chkAgibile.setSelected(selezionata.isAgibile());
            }
        });
    }

    public void setServizioAule(ServizioAule servizioAule) {
        this.servizioAule = servizioAule;
        aggiornaTabella();
    }

    @FXML
    public void aggiornaTabella() {
        if (servizioAule == null) return;
        List<Aula> aule = servizioAule.elenco();
        if (aule != null) {
            datiTabella.setAll(aule);
        } else {
            datiTabella.clear();
        }
    }

    @FXML
    private void gestisciInserisci() {
        if (!verificaServizio()) return;
        try {
            Aula nuova = costruisciAulaDaForm();
            servizioAule.inserisci(nuova);
            if (!nuova.isAgibile()) {
                servizioAule.setAgibile(nuova.getCodice(), false);
            }
            aggiornaTabella();
            pulisciCampi();
        } catch (NumberFormatException e) {
            mostraAlert(Alert.AlertType.ERROR, "Formato non valido", "Piano e capienza devono essere numeri interi.");
        } catch (DatiNonValidiException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
        }
    }

    @FXML
    private void gestisciModifica() {
        if (!verificaServizio()) return;
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un'aula dalla tabella per modificarla.");
            return;
        }
        try {
            Aula aggiornata = costruisciAulaDaForm();
            servizioAule.modifica(aggiornata);
            servizioAule.setAgibile(aggiornata.getCodice(), aggiornata.isAgibile());
            aggiornaTabella();
            pulisciCampi();
        } catch (NumberFormatException e) {
            mostraAlert(Alert.AlertType.ERROR, "Formato non valido", "Piano e capienza devono essere numeri interi.");
        } catch (DatiNonValidiException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
        }
    }

    @FXML
    private void gestisciElimina() {
        if (!verificaServizio()) return;
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un'aula da eliminare.");
            return;
        }
        servizioAule.cancella(selezionata.getCodice());
        aggiornaTabella();
        pulisciCampi();
    }

    @FXML
    private void gestisciCerca() {
        if (!verificaServizio()) return;
        List<Aula> trovate = servizioAule.cerca(txtRicerca.getText());
        if (trovate != null) {
            datiTabella.setAll(trovate);
        }
    }

    @FXML
    private void gestisciFiltraCapienza() {
        if (!verificaServizio()) return;
        try {
            int minima = Integer.parseInt(txtCapienzaMin.getText().trim());
            List<Aula> idonee = servizioAule.cercaPerCapienza(minima);
            if (idonee != null) {
                datiTabella.setAll(idonee);
            }
        } catch (NumberFormatException e) {
            mostraAlert(Alert.AlertType.ERROR, "Valore non valido", "Inserisci un numero intero per la capienza minima.");
        }
    }

    @FXML
    private void pulisciCampi() {
        txtCodice.clear();
        txtCodice.setDisable(false);
        txtNome.clear();
        txtEdificio.clear();
        txtPiano.clear();
        txtCapienza.clear();
        chkAgibile.setSelected(true);
        tabellaAule.getSelectionModel().clearSelection();
    }

    private Aula costruisciAulaDaForm() throws NumberFormatException {
        String codice = txtCodice.getText().trim();
        String nome = txtNome.getText().trim();
        String edificio = txtEdificio.getText().trim();
        int piano = Integer.parseInt(txtPiano.getText().trim());
        int capienza = Integer.parseInt(txtCapienza.getText().trim());

        Aula aula = new Aula(codice, nome, edificio, piano, capienza);
        aula.setAgibile(chkAgibile.isSelected());
        return aula;
    }

    private boolean verificaServizio() {
        if (servizioAule == null) {
            mostraAlert(Alert.AlertType.ERROR, "Errore di configurazione", "ServizioAule non inizializzato.");
            return false;
        }
        return true;
    }

    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}