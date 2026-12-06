package it.unisa.g14.gui;

import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import it.unisa.g14.servizi.ServizioAule;
import it.unisa.g14.servizi.ServizioDocenti;
import it.unisa.g14.servizi.ServizioPrenotazioni;
import java.time.LocalTime;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * @brief Controller del pannello di gestione delle prenotazioni.
 * @author Antonio Toriello
 */
public class PannelloPrenotazioni {

    @FXML private ComboBox<Aula> comboFiltroAula;
    @FXML private ComboBox<Docente> comboFiltroDocente;
    @FXML private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colData;
    @FXML private TableColumn<Prenotazione, String> colOrario;
    @FXML private TableColumn<Prenotazione, String> colAula;
    @FXML private TableColumn<Prenotazione, String> colDocente;
    @FXML private TableColumn<Prenotazione, String> colAttivita;
    @FXML private TableColumn<Prenotazione, String> colSerie;

    @FXML private DatePicker pickerData;
    @FXML private ComboBox<LocalTime> comboInizio;
    @FXML private ComboBox<LocalTime> comboFine;
    @FXML private ComboBox<Aula> comboAula;
    @FXML private ComboBox<Docente> comboDocente;
    @FXML private ComboBox<TipoAttivita> comboTipo;
    @FXML private TextField campoNomeAttivita;
    @FXML private CheckBox checkSerie;
    @FXML private DatePicker pickerTermine;

    private ServizioPrenotazioni servizioPrenotazioni;
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;

    /**
     * @brief Chiamato da JavaFX dopo il caricamento dell'FXML: prepara le ore selezionabili (08-20), i tipi di attivita' e il campo della data termine.
     */
    @FXML
    public void initialize() {
        for (int ora = 8; ora <= 19; ora++) {
            comboInizio.getItems().add(LocalTime.of(ora, 0));
        }
        for (int ora = 8; ora <= 20; ora++) {
            comboFine.getItems().add(LocalTime.of(ora, 0));
        }
        comboTipo.getItems().setAll(TipoAttivita.values());
        pickerTermine.disableProperty().bind(checkSerie.selectedProperty().not());
    }

    /**
     * @brief Collega il pannello ai servizi e aggiorna elenchi e tabella.
     * @param servizioPrenotazioni il servizio usato per leggere e modificare le prenotazioni
     * @param servizioAule         il servizio da cui leggere le aule per le liste di scelta
     * @param servizioDocenti      il servizio da cui leggere i docenti per le liste di scelta
     */
    public void setServizio(ServizioPrenotazioni servizioPrenotazioni,
                            ServizioAule servizioAule,
                            ServizioDocenti servizioDocenti) {
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        aggiornaDati();
    }

    private void aggiornaDati() {
        // TODO: popolare comboAula, comboDocente, filtri e tabellaPrenotazioni
    }

    @FXML
    private void onMostraTutte() {
        comboFiltroAula.setValue(null);
        comboFiltroDocente.setValue(null);
        aggiornaDati();
    }

    @FXML
    private void onAuleLibere() {
        // TODO: aprire dialogo ricerca aule libere per data e fascia oraria
    }

    @FXML
    private void onInserisci() {
        // TODO: creare prenotazione singola o serie settimanale tramite servizioPrenotazioni
    }

    @FXML
    private void onCambiaAula() {
        // TODO: spostare la prenotazione selezionata su un'altra aula
    }

    @FXML
    private void onCancella() {
        // TODO: cancellare la prenotazione selezionata
    }

    @FXML
    private void onCancellaSerie() {
        // TODO: cancellare l'intera serie della prenotazione selezionata
    }
}