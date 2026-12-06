package it.unisa.g14.gui;

import it.unisa.g14.servizi.ServizioAule;
import it.unisa.g14.servizi.ServizioDocenti;
import it.unisa.g14.servizi.ServizioPrenotazioni;
import javafx.fxml.FXML;

/**
 * @brief Controller della finestra principale: distribuisce i servizi ai pannelli.
 * @author Antonio Toriello
 */
public class FinestraPrincipale {

    @FXML private PannelloAule pannelloAuleController;
    @FXML private PannelloDocenti pannelloDocentiController;
    @FXML private PannelloPrenotazioni pannelloPrenotazioniController;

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