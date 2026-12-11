package it.unisa.g14.gui;

import it.unisa.g14.servizi.ServizioAule;
import it.unisa.g14.servizi.ServizioDocenti;
import it.unisa.g14.servizi.ServizioPrenotazioni;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;

/**
 * @brief Controller della finestra principale: distribuisce i servizi ai pannelli.
 * @author Antonio Toriello
 */
public class FinestraPrincipale {

    @FXML private PannelloAule pannelloAuleController;
    @FXML private PannelloDocenti pannelloDocentiController;
    @FXML private PannelloPrenotazioni pannelloPrenotazioniController;
    @FXML private Tab schedaPrenotazioni;

    /**
     * @brief Chiamato da JavaFX quando la scheda Prenotazioni viene aperta o lasciata.
     *
     * All'apertura ricarica la tabella: cancellare un'aula o un docente nelle altre
     * schede cancella anche le loro prenotazioni, che non devono piu' comparire.
     */
    @FXML
    private void onSchedaPrenotazioni() {
        if (schedaPrenotazioni.isSelected() && pannelloPrenotazioniController != null) {
            pannelloPrenotazioniController.aggiornaTabella();
        }
    }

    /**
     * @brief Collega i servizi applicativi ai tre pannelli delle schede.
     * @param servizioAule         il servizio delle aule, passato a PannelloAule
     * @param servizioDocenti      il servizio dei docenti, passato a PannelloDocenti
     * @param servizioPrenotazioni il servizio delle prenotazioni, passato a PannelloPrenotazioni
     */
    public void initServizi(ServizioAule servizioAule,
                            ServizioDocenti servizioDocenti,
                            ServizioPrenotazioni servizioPrenotazioni) {
        if (pannelloAuleController != null) {
            pannelloAuleController.setServizio(servizioAule);
        }
        if (pannelloDocentiController != null) {
            pannelloDocentiController.setServizio(servizioDocenti);
        }
        if (pannelloPrenotazioniController != null) {
            pannelloPrenotazioniController.setServizio(servizioPrenotazioni, servizioAule, servizioDocenti);
        }
    }
}