package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Docente;
import it.unisa.g14.modello.Prenotazione;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce le operazioni sui docenti: inserimento, modifica, cancellazione, elenco e ricerca.
 * @author vtvcc
 */
public class ServizioDocenti {

    private final Archivio archivio;
    private final ArchivioFile file;

    /**
     * @brief Costruisce il servizio per la gestione dei docenti.
     * @param archivio archivio in memoria dei dati
     * @param file gestore del salvataggio su file
     */
    public ServizioDocenti(Archivio archivio, ArchivioFile file) {
        this.archivio = archivio;
        this.file = file;
    }

    /**
     * @brief Inserisce un nuovo docente e salva su file.
     * @param d il docente da inserire
     * @throws DatiNonValidiException se un campo è vuoto, non valido o l'email esiste già
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void inserisci(Docente d) throws DatiNonValidiException, SalvataggioException {
        validaDati(d);

        if (archivio.trovaDocente(d.getEmail().trim()) != null) {
            throw new DatiNonValidiException("Esiste già un docente con e-mail: " + d.getEmail());
        }

        archivio.aggiungiDocente(d);
        try {
            file.salva(archivio);
        } catch (IOException e) {
            archivio.rimuoviDocente(d);
            throw new SalvataggioException("Errore durante il salvataggio del docente su file.");
        }
    }

    /**
     * @brief Modifica i dati di un docente esistente e salva su file.
     * @param d il docente con i dati aggiornati
     * @throws DatiNonValidiException se i dati inseriti non sono validi o il docente non esiste
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void modifica(Docente d) throws DatiNonValidiException, SalvataggioException {
        validaDati(d);

        Docente daModificare = archivio.trovaDocente(d.getEmail().trim());
        if (daModificare == null) {
            throw new DatiNonValidiException("Docente non trovato con e-mail: " + d.getEmail());
        }

        String vecchioNome = daModificare.getNome();
        String vecchioCognome = daModificare.getCognome();

        daModificare.setNome(d.getNome());
        daModificare.setCognome(d.getCognome());

        try {
            file.salva(archivio);
        } catch (IOException e) {
            daModificare.setNome(vecchioNome);
            daModificare.setCognome(vecchioCognome);
            throw new SalvataggioException("Errore durante il salvataggio delle modifiche sul docente.");
        }
    }

    /**
     * @brief Cancella un docente data la sua email, insieme alle sue prenotazioni, e salva su file.
     * @param email l'email univoca del docente da eliminare
     * @throws SalvataggioException se il salvataggio su file non riesce
     */
    public void cancella(String email) throws SalvataggioException {
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        Docente daRimuovere = archivio.trovaDocente(email.trim());
        if (daRimuovere == null) {
            return;
        }

        // senza il docente le sue prenotazioni non hanno senso: si cancellano anche quelle
        List<Prenotazione> prenotazioniRimosse = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getEmailDocente() != null && p.getEmailDocente().equalsIgnoreCase(email.trim())) {
                prenotazioniRimosse.add(p);
            }
        }
        for (Prenotazione p : prenotazioniRimosse) {
            archivio.rimuoviPrenotazione(p);
        }
        archivio.rimuoviDocente(daRimuovere);
        try {
            file.salva(archivio);
        } catch (IOException e) {
            archivio.aggiungiDocente(daRimuovere);
            for (Prenotazione p : prenotazioniRimosse) {
                archivio.aggiungiPrenotazione(p);
            }
            throw new SalvataggioException("Errore durante il salvataggio dopo la cancellazione del docente.");
        }
    }

    /**
     * @brief Restituisce l'elenco dei docenti ordinato per cognome e poi per nome (FI2.4).
     * @return lista ordinata di tutti i docenti
     */
    public List<Docente> elenco() {
        List<Docente> ordinati = archivio.getDocenti(); // è già una copia, ordinarla non tocca l'archivio
        // Comparator scritto come lambda: prima il cognome, a parità di cognome il nome
        ordinati.sort((d1, d2) -> {
            int confronto = d1.getCognome().compareToIgnoreCase(d2.getCognome());
            if (confronto != 0) {
                return confronto;
            }
            return d1.getNome().compareToIgnoreCase(d2.getNome());
        });
        return ordinati;
    }

    /**
     * @brief Cerca i docenti per cognome (anche parziale) o per e-mail intera (A10).
     * @param testo criterio di ricerca (cognome o email)
     * @return lista dei docenti trovati
     */
    public List<Docente> cerca(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return elenco();
        }

        String filtro = testo.trim();
        String filtroMinuscolo = filtro.toLowerCase();
        List<Docente> risultati = new ArrayList<>();

        for (Docente d : elenco()) {
            boolean matchCognome = d.getCognome() != null
                    && d.getCognome().toLowerCase().contains(filtroMinuscolo);
            boolean matchEmail = d.getEmail() != null
                    && d.getEmail().equalsIgnoreCase(filtro);

            if (matchCognome || matchEmail) {
                risultati.add(d);
            }
        }
        return risultati;
    }

    /**
     * @brief Verifica che i campi obbligatori del docente siano validi.
     * @param d docente da controllare
     * @throws DatiNonValidiException se uno dei campi non rispetta i vincoli
     */
    private void validaDati(Docente d) throws DatiNonValidiException {
        if (d == null) {
            throw new DatiNonValidiException("Dati del docente mancanti.");
        }
        if (d.getEmail() == null || d.getEmail().trim().isEmpty()) {
            throw new DatiNonValidiException("L'e-mail del docente è obbligatoria.");
        }
        String email = d.getEmail().trim();
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || email.indexOf('.', atIndex) <= atIndex + 1) {
            throw new DatiNonValidiException("Formato e-mail non valido: " + email);
        }
        if (d.getNome() == null || d.getNome().trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome del docente è obbligatorio.");
        }
        if (d.getCognome() == null || d.getCognome().trim().isEmpty()) {
            throw new DatiNonValidiException("Il cognome del docente è obbligatorio.");
        }
    }
}