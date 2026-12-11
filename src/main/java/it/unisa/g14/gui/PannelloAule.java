package it.unisa.g14.gui;

import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.servizi.ServizioAule;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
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
        colCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colPiano.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPiano()));
        colCapienza.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCapienza()));
        colAgibile.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAgibile() ? "Sì" : "No"));

        // selezionando una riga, i suoi dati vanno nei campi; il codice non si modifica
        tabellaAule.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, aula) -> {
            if (aula == null) {
                return;
            }
            campoCodice.setText(aula.getCodice());
            campoCodice.setDisable(true);
            campoNome.setText(aula.getNome());
            campoEdificio.setText(aula.getEdificio());
            campoPiano.setText(String.valueOf(aula.getPiano()));
            campoCapienza.setText(String.valueOf(aula.getCapienza()));
            checkNonAgibile.setSelected(!aula.isAgibile());
        });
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
        if (servizioAule == null) {
            return;
        }
        tabellaAule.getItems().setAll(servizioAule.elenco());
    }

    @FXML
    private void onCerca() {
        if (servizioAule == null) {
            return;
        }
        List<Aula> risultati = servizioAule.cerca(campoRicerca.getText());

        String testoCapienza = campoCapienzaMin.getText().trim();
        if (!testoCapienza.isEmpty()) {
            int minima;
            try {
                minima = Integer.parseInt(testoCapienza);
            } catch (NumberFormatException e) {
                mostraErrore("La capienza minima deve essere un numero intero.");
                return;
            }
            // cercaPerCapienza restituisce solo le aule agibili con capienza sufficiente
            List<Aula> perCapienza = servizioAule.cercaPerCapienza(minima);
            List<Aula> filtrate = new ArrayList<>();
            for (Aula a : risultati) {
                if (perCapienza.contains(a)) {
                    filtrate.add(a);
                }
            }
            risultati = filtrate;
        }
        tabellaAule.getItems().setAll(risultati);
    }

    @FXML
    private void onMostraTutte() {
        campoRicerca.clear();
        campoCapienzaMin.clear();
        aggiornaTabella();
    }

    @FXML
    private void onInserisci() {
        Aula aula = leggiCampi();
        if (aula == null) {
            return;
        }
        try {
            servizioAule.inserisci(aula);
            aggiornaTabella();
            onPulisci();
        } catch (DatiNonValidiException | SalvataggioException e) {
            mostraErrore(e.getMessage());
        }
    }

    @FXML
    private void onModifica() {
        if (tabellaAule.getSelectionModel().getSelectedItem() == null) {
            mostraErrore("Seleziona prima un'aula dalla tabella.");
            return;
        }
        Aula aula = leggiCampi();
        if (aula == null) {
            return;
        }
        try {
            servizioAule.modifica(aula);
            aggiornaTabella();
            onPulisci();
        } catch (DatiNonValidiException | SalvataggioException e) {
            mostraErrore(e.getMessage());
        }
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
        if (!chiediConferma("Cancellare l'aula " + selezionata.getCodice()
                + "? Verranno cancellate anche le sue prenotazioni.")) {
            return;
        }
        try {
            servizioAule.cancella(selezionata.getCodice());
            aggiornaTabella();
            onPulisci();
        } catch (SalvataggioException e) {
            mostraErrore(e.getMessage());
        }
    }

    /**
     * @brief Legge i campi del modulo e crea un'Aula.
     * @return l'aula letta, oppure null se piano o capienza non sono numeri (l'errore è già mostrato)
     */
    private Aula leggiCampi() {
        if (servizioAule == null) {
            return null;
        }
        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(campoPiano.getText().trim());
        } catch (NumberFormatException e) {
            mostraErrore("Il piano deve essere un numero intero.");
            return null;
        }
        try {
            capienza = Integer.parseInt(campoCapienza.getText().trim());
        } catch (NumberFormatException e) {
            mostraErrore("La capienza deve essere un numero intero.");
            return null;
        }
        Aula aula = new Aula(campoCodice.getText().trim(), campoNome.getText().trim(),
                campoEdificio.getText().trim(), piano, capienza);
        aula.setAgibile(!checkNonAgibile.isSelected());
        return aula;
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
