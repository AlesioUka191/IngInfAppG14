package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Prenotazione;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce le operazioni sulle aule: inserimento, modifica, cancellazione, ricerca e stato di agibilità.
 * @author vtvcc
 */
public class ServizioAule {

    private final Archivio archivio;
    private final ArchivioFile file;

    /**
     * @brief Costruisce il servizio per la gestione delle aule.
     * @param archivio archivio in memoria dei dati
     * @param file gestore del salvataggio su file
     */
    public ServizioAule(Archivio archivio, ArchivioFile file) {
        this.archivio = archivio;
        this.file = file;
    }

    /**
     * @brief Inserisce una nuova aula e salva su file (FI1.1).
     * @param a l'aula da inserire
     * @throws DatiNonValidiException se un campo è vuoto, non valido o il codice esiste già
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void inserisci(Aula a) throws DatiNonValidiException, SalvataggioException {
        validaDati(a);

        if (archivio.trovaAula(a.getCodice().trim()) != null) {
            throw new DatiNonValidiException("Esiste già un'aula con codice: " + a.getCodice());
        }

        archivio.aggiungiAula(a);
        try {
            file.salva(archivio);
        } catch (IOException e) {
            archivio.rimuoviAula(a);
            throw new SalvataggioException("Errore durante il salvataggio dell'aula su file.");
        }
    }

    /**
     * @brief Modifica i dati di un'aula esistente e salva su file.
     * @param a l'aula con i dati aggiornati
     * @throws DatiNonValidiException se i dati inseriti non sono validi o l'aula non esiste
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void modifica(Aula a) throws DatiNonValidiException, SalvataggioException {
        validaDati(a);

        Aula daModificare = archivio.trovaAula(a.getCodice().trim());
        if (daModificare == null) {
            throw new DatiNonValidiException("Aula non trovata con codice: " + a.getCodice());
        }

        String vecchioNome = daModificare.getNome();
        String vecchioEdificio = daModificare.getEdificio();
        int vecchioPiano = daModificare.getPiano();
        int vecchiaCapienza = daModificare.getCapienza();
        boolean vecchiaAgibilita = daModificare.isAgibile();

        daModificare.setNome(a.getNome());
        daModificare.setEdificio(a.getEdificio());
        daModificare.setPiano(a.getPiano());
        daModificare.setCapienza(a.getCapienza());
        daModificare.setAgibile(a.isAgibile());

        try {
            file.salva(archivio);
        } catch (IOException e) {
            daModificare.setNome(vecchioNome);
            daModificare.setEdificio(vecchioEdificio);
            daModificare.setPiano(vecchioPiano);
            daModificare.setCapienza(vecchiaCapienza);
            daModificare.setAgibile(vecchiaAgibilita);
            throw new SalvataggioException("Errore durante il salvataggio delle modifiche sull'aula.");
        }
    }

    /**
     * @brief Cancella un'aula dato il suo codice e rimuove le relative prenotazioni (FI1.3).
     * @param codice il codice univoco dell'aula da eliminare
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void cancella(String codice) throws SalvataggioException {
        if (codice == null || codice.trim().isEmpty()) {
            return;
        }

        Aula daRimuovere = archivio.trovaAula(codice.trim());
        if (daRimuovere == null) {
            return;
        }

        List<Prenotazione> prenotazioniRimosse = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getCodiceAula() != null && p.getCodiceAula().equalsIgnoreCase(codice.trim())) {
                prenotazioniRimosse.add(p);
            }
        }

        for (Prenotazione p : prenotazioniRimosse) {
            archivio.rimuoviPrenotazione(p);
        }
        archivio.rimuoviAula(daRimuovere);

        try {
            file.salva(archivio);
        } catch (IOException e) {
            archivio.aggiungiAula(daRimuovere);
            for (Prenotazione p : prenotazioniRimosse) {
                archivio.aggiungiPrenotazione(p);
            }
            throw new SalvataggioException("Errore durante il salvataggio dopo la cancellazione dell'aula.");
        }
    }

    /**
     * @brief Restituisce l'elenco completo delle aule.
     * @return lista di tutte le aule
     */
    public List<Aula> elenco() {
        return archivio.getAule(); // è già una copia
    }

    /**
     * @brief Cerca le aule il cui codice, nome o edificio contiene il testo specificato.
     * @param testo criterio di ricerca
     * @return lista delle aule trovate
     */
    public List<Aula> cerca(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return elenco();
        }

        String filtro = testo.trim().toLowerCase();
        List<Aula> risultati = new ArrayList<>();

        for (Aula a : archivio.getAule()) {
            if ((a.getCodice() != null && a.getCodice().toLowerCase().contains(filtro))
                    || (a.getNome() != null && a.getNome().toLowerCase().contains(filtro))
                    || (a.getEdificio() != null && a.getEdificio().toLowerCase().contains(filtro))) {
                risultati.add(a);
            }
        }
        return risultati;
    }

    /**
     * @brief Cerca le aule agibili con capienza almeno pari a quella minima richiesta.
     * @param minima capienza minima richiesta
     * @return lista delle aule idonee
     */
    public List<Aula> cercaPerCapienza(int minima) {
        List<Aula> risultati = new ArrayList<>();

        for (Aula a : archivio.getAule()) {
            if (a.isAgibile() && a.getCapienza() >= minima) {
                risultati.add(a);
            }
        }
        return risultati;
    }

    /**
     * @brief Imposta lo stato di agibilità di un'aula e salva su file.
     * @param codice il codice dell'aula
     * @param agibile true per renderla agibile, false per renderla non agibile
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void setAgibile(String codice, boolean agibile) throws SalvataggioException {
        if (codice == null || codice.trim().isEmpty()) {
            return;
        }

        Aula aula = archivio.trovaAula(codice.trim());
        if (aula != null) {
            boolean statoPrecedente = aula.isAgibile();
            aula.setAgibile(agibile);
            try {
                file.salva(archivio);
            } catch (IOException e) {
                aula.setAgibile(statoPrecedente);
                throw new SalvataggioException("Errore durante il salvataggio dello stato di agibilità.");
            }
        }
    }

    /**
     * @brief Verifica che i campi obbligatori dell'aula siano validi.
     * @param a aula da controllare
     * @throws DatiNonValidiException se uno dei campi non rispetta i vincoli
     */
    private void validaDati(Aula a) throws DatiNonValidiException {
        if (a == null) {
            throw new DatiNonValidiException("Dati dell'aula mancanti.");
        }
        if (a.getCodice() == null || a.getCodice().trim().isEmpty()) {
            throw new DatiNonValidiException("Il codice dell'aula è obbligatorio.");
        }
        if (a.getNome() == null || a.getNome().trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome dell'aula è obbligatorio.");
        }
        if (a.getEdificio() == null || a.getEdificio().trim().isEmpty()) {
            throw new DatiNonValidiException("L'edificio dell'aula è obbligatorio.");
        }
        if (a.getCapienza() <= 0) {
            throw new DatiNonValidiException("La capienza deve essere maggiore di zero.");
        }
    }
}