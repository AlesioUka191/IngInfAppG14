package it.unisa.g14.gui;

import it.unisa.g14.eccezioni.ConflittoException;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import it.unisa.g14.modello.TipoAttivita;
import it.unisa.g14.servizi.ServizioAule;
import it.unisa.g14.servizi.ServizioDocenti;
import it.unisa.g14.servizi.ServizioPrenotazioni;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

/**
 * @brief Controller del pannello di gestione delle prenotazioni.
 * @author Antonio Toriello
 */
public class PannelloPrenotazioni {

    /** Formato delle date mostrate in tabella e nei messaggi. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

        // Aula e Docente non hanno toString(): si dice alle combo come mostrarli
        StringConverter<Aula> testoAula = new StringConverter<>() {
            @Override public String toString(Aula a) {
                return a == null ? "" : a.getCodice() + " - " + a.getNome();
            }
            @Override public Aula fromString(String s) { return null; }
        };
        StringConverter<Docente> testoDocente = new StringConverter<>() {
            @Override public String toString(Docente d) {
                return d == null ? "" : d.getCognome() + " " + d.getNome();
            }
            @Override public Docente fromString(String s) { return null; }
        };
        comboAula.setConverter(testoAula);
        comboFiltroAula.setConverter(testoAula);
        comboDocente.setConverter(testoDocente);
        comboFiltroDocente.setConverter(testoDocente);

        // le aule e i docenti possono cambiare nelle altre schede: si ricaricano all'apertura della combo
        comboAula.setOnShowing(e -> comboAula.getItems().setAll(servizioAule.elenco()));
        comboFiltroAula.setOnShowing(e -> comboFiltroAula.getItems().setAll(servizioAule.elenco()));
        comboDocente.setOnShowing(e -> comboDocente.getItems().setAll(servizioDocenti.elenco()));
        comboFiltroDocente.setOnShowing(e -> comboFiltroDocente.getItems().setAll(servizioDocenti.elenco()));

        // cambiando un filtro la tabella si aggiorna subito
        comboFiltroAula.valueProperty().addListener((obs, vecchio, nuovo) -> aggiornaTabella());
        comboFiltroDocente.valueProperty().addListener((obs, vecchio, nuovo) -> aggiornaTabella());

        colData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getData() == null ? "" : c.getValue().getData().format(FORMATO_DATA)));
        colOrario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInizio() + " - " + c.getValue().getFine()));
        colAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodiceAula()));
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(nomeDocente(c.getValue().getEmailDocente())));
        colAttivita.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTipo() + " - " + c.getValue().getNomeAttivita()));
        colSerie.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getIdSerie() == null ? "" : "Sì"));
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
        if (servizioAule == null || servizioDocenti == null) {
            return;
        }
        List<Aula> aule = servizioAule.elenco();
        List<Docente> docenti = servizioDocenti.elenco();
        comboAula.getItems().setAll(aule);
        comboFiltroAula.getItems().setAll(aule);
        comboDocente.getItems().setAll(docenti);
        comboFiltroDocente.getItems().setAll(docenti);
        aggiornaTabella();
    }

    private void aggiornaTabella() {
        if (servizioPrenotazioni == null) {
            return;
        }
        Aula filtroAula = comboFiltroAula.getValue();
        Docente filtroDocente = comboFiltroDocente.getValue();
        tabellaPrenotazioni.getItems().setAll(servizioPrenotazioni.elenca(
                filtroAula == null ? null : filtroAula.getCodice(),
                filtroDocente == null ? null : filtroDocente.getEmail()));
    }

    @FXML
    private void onMostraTutte() {
        comboFiltroAula.setValue(null);
        comboFiltroDocente.setValue(null);
        aggiornaDati();
    }

    @FXML
    private void onAuleLibere() {
        DatePicker data = new DatePicker(LocalDate.now());
        ComboBox<LocalTime> inizio = new ComboBox<>();
        ComboBox<LocalTime> fine = new ComboBox<>();
        inizio.getItems().setAll(comboInizio.getItems());
        fine.getItems().setAll(comboFine.getItems());

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(10));
        griglia.addRow(0, new Label("Data:"), data);
        griglia.addRow(1, new Label("Inizio:"), inizio);
        griglia.addRow(2, new Label("Fine:"), fine);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Aule libere");
        dialogo.setHeaderText("Cerca le aule libere in una data e fascia oraria");
        dialogo.getDialogPane().setContent(griglia);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> scelta = dialogo.showAndWait();
        if (scelta.isEmpty() || scelta.get() != ButtonType.OK) {
            return;
        }
        if (data.getValue() == null || inizio.getValue() == null || fine.getValue() == null) {
            mostraErrore("Indica data, ora di inizio e ora di fine.");
            return;
        }
        if (!fine.getValue().isAfter(inizio.getValue())) {
            mostraErrore("L'ora di fine deve venire dopo l'ora di inizio.");
            return;
        }

        List<Aula> libere = servizioPrenotazioni.cercaAuleLibere(data.getValue(), inizio.getValue(), fine.getValue());
        StringBuilder testo = new StringBuilder();
        for (Aula a : libere) {
            testo.append(a.getCodice()).append(" - ").append(a.getNome())
                 .append(" (").append(a.getCapienza()).append(" posti)\n");
        }
        Alert risultato = new Alert(Alert.AlertType.INFORMATION,
                libere.isEmpty() ? "Nessuna aula libera in questa fascia." : testo.toString(),
                ButtonType.OK);
        risultato.setTitle("Aule libere");
        risultato.setHeaderText("Aule libere il " + data.getValue().format(FORMATO_DATA)
                + " dalle " + inizio.getValue() + " alle " + fine.getValue());
        risultato.showAndWait();
    }

    @FXML
    private void onInserisci() {
        if (pickerData.getValue() == null || comboInizio.getValue() == null || comboFine.getValue() == null
                || comboAula.getValue() == null || comboDocente.getValue() == null
                || comboTipo.getValue() == null || campoNomeAttivita.getText().trim().isEmpty()) {
            mostraErrore("Compila tutti i campi della prenotazione.");
            return;
        }
        Prenotazione p = new Prenotazione(comboAula.getValue().getCodice(), comboDocente.getValue().getEmail(),
                comboTipo.getValue(), campoNomeAttivita.getText().trim(),
                pickerData.getValue(), comboInizio.getValue(), comboFine.getValue());
        try {
            if (checkSerie.isSelected()) {
                if (pickerTermine.getValue() == null) {
                    mostraErrore("Indica la data termine della serie.");
                    return;
                }
                int create = servizioPrenotazioni.inserisciSerie(p, pickerTermine.getValue());
                mostraInfo("Serie inserita: " + create + " prenotazioni create.");
            } else {
                servizioPrenotazioni.inserisci(p);
            }
            aggiornaTabella();
            pulisciCampi();
        } catch (DatiNonValidiException | ConflittoException e) {
            mostraErrore(e.getMessage());
        }
    }

    @FXML
    private void onCambiaAula() {
        Prenotazione selezionata = prenotazioneSelezionata();
        if (selezionata == null) {
            return;
        }
        List<String> codici = new java.util.ArrayList<>();
        for (Aula a : servizioAule.elenco()) {
            codici.add(a.getCodice());
        }
        ChoiceDialog<String> dialogo = new ChoiceDialog<>(null, codici);
        dialogo.setTitle("Cambia aula");
        dialogo.setHeaderText("Prenotazione del " + selezionata.getData().format(FORMATO_DATA)
                + " " + selezionata.getInizio() + " - " + selezionata.getFine()
                + ", aula attuale " + selezionata.getCodiceAula());
        dialogo.setContentText("Nuova aula:");
        Optional<String> nuova = dialogo.showAndWait();
        if (nuova.isEmpty()) {
            return;
        }
        try {
            servizioPrenotazioni.cambiaAula(selezionata.getId(), nuova.get());
            aggiornaTabella();
        } catch (DatiNonValidiException | ConflittoException e) {
            mostraErrore(e.getMessage());
        }
    }

    @FXML
    private void onCancella() {
        Prenotazione selezionata = prenotazioneSelezionata();
        if (selezionata == null) {
            return;
        }
        if (!chiediConferma("Cancellare la prenotazione del " + selezionata.getData().format(FORMATO_DATA)
                + " in aula " + selezionata.getCodiceAula() + "?")) {
            return;
        }
        servizioPrenotazioni.cancella(selezionata.getId());
        aggiornaTabella();
    }

    @FXML
    private void onCancellaSerie() {
        Prenotazione selezionata = prenotazioneSelezionata();
        if (selezionata == null) {
            return;
        }
        if (selezionata.getIdSerie() == null) {
            mostraErrore("La prenotazione selezionata non fa parte di una serie.");
            return;
        }
        if (!chiediConferma("Cancellare tutte le occorrenze future della serie?")) {
            return;
        }
        servizioPrenotazioni.cancellaSerie(selezionata.getIdSerie());
        aggiornaTabella();
    }

    /** @brief La prenotazione selezionata in tabella; se manca mostra un errore e restituisce null. */
    private Prenotazione prenotazioneSelezionata() {
        Prenotazione p = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (p == null) {
            mostraErrore("Seleziona prima una prenotazione dalla tabella.");
        }
        return p;
    }

    /** @brief Nome e cognome del docente con quell'e-mail, oppure l'e-mail se non lo trova. */
    private String nomeDocente(String email) {
        if (servizioDocenti != null && email != null) {
            for (Docente d : servizioDocenti.elenco()) {
                if (email.equalsIgnoreCase(d.getEmail())) {
                    return d.getCognome() + " " + d.getNome();
                }
            }
        }
        return email == null ? "" : email;
    }

    private void pulisciCampi() {
        pickerData.setValue(null);
        comboInizio.setValue(null);
        comboFine.setValue(null);
        comboAula.setValue(null);
        comboDocente.setValue(null);
        comboTipo.setValue(null);
        campoNomeAttivita.clear();
        checkSerie.setSelected(false);
        pickerTermine.setValue(null);
    }

    private boolean chiediConferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, messaggio, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == ButtonType.YES;
    }

    private void mostraInfo(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
