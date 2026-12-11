package it.unisa.g14.servizi;

import it.unisa.g14.archivio.Archivio;
import it.unisa.g14.archivio.ArchivioFile;
import it.unisa.g14.eccezioni.ConflittoException;
import it.unisa.g14.eccezioni.DatiNonValidiException;
import it.unisa.g14.eccezioni.SalvataggioException;
import it.unisa.g14.modello.Aula;
import it.unisa.g14.modello.Prenotazione;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce le prenotazioni: inserimento singolo e ricorrente, cambio aula,
 *        cancellazione, ricerca delle aule libere ed elenco (UC3.1-UC3.8).
 *
 * E' l'unica classe che la grafica usa per le prenotazioni. Ogni metodo che
 * modifica i dati segue sempre lo stesso schema:
 * 1. controlla i dati e, se non vanno bene, lancia DatiNonValidiException;
 * 2. chiede a ControlloSovrapposizioni se c'e' un conflitto e, se c'e', lancia
 *    ConflittoException;
 * 3. modifica la lista delle prenotazioni in Archivio;
 * 4. salva su file con ArchivioFile (NF1.2); se il salvataggio non riesce,
 *    annulla la modifica in memoria e lancia SalvataggioException, cosi' memoria
 *    e file restano uguali (come in ServizioAule e ServizioDocenti).
 * @author Alessandro Ruocco
 */
public class ServizioPrenotazioni {

    /** Prima ora di inizio possibile (ED3.2). */
    private static final LocalTime PRIMA_ORA = LocalTime.of(8, 0);
    /** Ultima ora di fine possibile (ED3.2). */
    private static final LocalTime ULTIMA_ORA = LocalTime.of(20, 0);
    /** Formato delle date nei messaggi per l'utente, ad esempio 14/12/2026. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Dati in memoria: aule, docenti e prenotazioni (classe di Alesio). */
    private final Archivio archivio;
    /** Salvataggio dell'archivio nel file JSON (classe di Alesio). */
    private final ArchivioFile file;
    /** Controllo delle sovrapposizioni (UC3.3). */
    private final ControlloSovrapposizioni controllo;

    /**
     * @brief Crea il servizio collegato ad archivio, file e controllo delle sovrapposizioni.
     *
     * @param archivio  i dati in memoria
     * @param file      il gestore del file su cui salvare
     * @param controllo il controllo delle sovrapposizioni, creato sullo stesso archivio
     */
    public ServizioPrenotazioni(Archivio archivio, ArchivioFile file, ControlloSovrapposizioni controllo) {
        this.archivio = archivio;
        this.file = file;
        this.controllo = controllo;
    }

    /**
     * @brief Inserisce una prenotazione singola e salva su file (UC3.1, FI3.1).
     *
     * Controlli, nell'ordine:
     * - tutti i campi presenti (ED3.1);
     * - aula e docente esistono nell'archivio, aula agibile (FI1.9);
     * - ore intere, inizio dalle 08:00 alle 19:00, fine dalle 09:00 alle 20:00,
     *   fine dopo l'inizio (ED3.2);
     * - data non passata e, se e' oggi, ora di inizio non passata (ED3.3);
     * - nessuna sovrapposizione su aula e docente (UC3.3, FI3.3, FI3.4).
     *
     * @param p la prenotazione da inserire, creata con il costruttore di Prenotazione
     * @throws DatiNonValidiException se un dato manca o non rispetta le regole sopra
     * @throws ConflittoException     se l'aula o il docente sono gia' occupati; il messaggio
     *                                dice quale dei due e con quale prenotazione
     * @throws SalvataggioException   se il salvataggio su file non riesce (la prenotazione non resta)
     */
    public void inserisci(Prenotazione p)
            throws DatiNonValidiException, ConflittoException, SalvataggioException {
        validaDati(p);
        controllaNonPassata(p.getData(), p.getInizio());

        Conflitto c = controllo.verifica(p, false);
        if (c != null) {
            throw new ConflittoException(messaggioConflitto(c));
        }

        archivio.aggiungiPrenotazione(p);
        try {
            file.salva(archivio);
        } catch (IOException e) {
            archivio.rimuoviPrenotazione(p);
            throw new SalvataggioException("Errore durante il salvataggio della prenotazione su file.");
        }
    }

    /**
     * @brief Inserisce una prenotazione ricorrente settimanale e salva su file (UC3.2, FI3.2).
     *
     * Crea un'occorrenza ogni 7 giorni, dalla data di prima fino a termine compreso,
     * tutte con lo stesso idSerie (ED3.5) e lo stesso orario. Come idSerie si usa
     * l'id della prima occorrenza, che e' gia' unico.
     * Tutto o niente (A5, FI3.5): prima controlla tutte le date e, se anche una sola
     * e' in conflitto, non salva nessuna occorrenza.
     *
     * @param prima   la prima occorrenza della serie, con tutti i dati
     * @param termine l'ultima data possibile della serie, compresa
     * @return il numero di occorrenze create
     * @throws DatiNonValidiException se i dati di prima non sono validi (come in inserisci)
     *                                o se termine non viene dopo la prima data (ED3.4)
     * @throws ConflittoException     se almeno una data e' in conflitto; il messaggio
     *                                elenca tutte le date in conflitto (FI3.5)
     * @throws SalvataggioException   se il salvataggio su file non riesce (non resta nessuna occorrenza)
     */
    public int inserisciSerie(Prenotazione prima, LocalDate termine)
            throws DatiNonValidiException, ConflittoException, SalvataggioException {
        validaDati(prima);
        controllaNonPassata(prima.getData(), prima.getInizio());
        if (termine == null || !termine.isAfter(prima.getData())) {
            throw new DatiNonValidiException("La data termine deve venire dopo la prima data della serie.");
        }

        // 1. prepara tutte le occorrenze, una ogni 7 giorni
        List<Prenotazione> occorrenze = new ArrayList<>();
        occorrenze.add(prima);
        LocalDate data = prima.getData().plusWeeks(1);
        while (!data.isAfter(termine)) {
            occorrenze.add(new Prenotazione(prima.getCodiceAula(), prima.getEmailDocente(), prima.getTipo(),
                    prima.getNomeAttivita(), data, prima.getInizio(), prima.getFine()));
            data = data.plusWeeks(1);
        }

        // 2. controlla tutte le date senza modificare niente (tutto o niente)
        String dateInConflitto = "";
        for (Prenotazione o : occorrenze) {
            if (controllo.verifica(o, false) != null) {
                if (!dateInConflitto.isEmpty()) {
                    dateInConflitto += ", ";
                }
                dateInConflitto += o.getData().format(FORMATO_DATA);
            }
        }
        if (!dateInConflitto.isEmpty()) {
            throw new ConflittoException("La serie non è stata inserita: aula o docente già occupati il "
                    + dateInConflitto + ".");
        }

        // 3. nessun conflitto: stesso idSerie per tutte, poi si aggiungono e si salva
        String idSerie = prima.getId();
        for (Prenotazione o : occorrenze) {
            o.setIdSerie(idSerie);
            archivio.aggiungiPrenotazione(o);
        }
        try {
            file.salva(archivio);
        } catch (IOException e) {
            for (Prenotazione o : occorrenze) {
                archivio.rimuoviPrenotazione(o);
            }
            throw new SalvataggioException("Errore durante il salvataggio della serie su file.");
        }
        return occorrenze.size();
    }

    /**
     * @brief Sposta una prenotazione in un'altra aula e salva su file (UC3.8, FI3.14).
     *
     * Docente, data e orario restano uguali. Se la prenotazione fa parte di una
     * serie, il cambio vale solo per quella data. Il controllo delle sovrapposizioni
     * guarda solo l'aula (verifica con soloAula = true), perche' il docente non cambia.
     * Se il salvataggio non riesce, la prenotazione torna all'aula di prima (UC3.8, 5a).
     *
     * @param id        l'identificativo della prenotazione da spostare
     * @param nuovaAula il codice della nuova aula
     * @throws DatiNonValidiException se la prenotazione o l'aula non esistono, se l'aula
     *                                e' quella attuale o non e' agibile (FI1.9)
     * @throws ConflittoException     se la nuova aula e' occupata in quella fascia oraria
     * @throws SalvataggioException   se il salvataggio su file non riesce
     */
    public void cambiaAula(String id, String nuovaAula)
            throws DatiNonValidiException, ConflittoException, SalvataggioException {
        Prenotazione p = archivio.trovaPrenotazione(id);
        if (p == null) {
            throw new DatiNonValidiException("Prenotazione non trovata.");
        }
        Aula aula = archivio.trovaAula(nuovaAula == null ? null : nuovaAula.trim());
        if (aula == null) {
            throw new DatiNonValidiException("L'aula " + nuovaAula + " non esiste.");
        }
        if (!aula.isAgibile()) {
            throw new DatiNonValidiException("L'aula " + aula.getCodice() + " non è agibile.");
        }
        if (aula.getCodice().equalsIgnoreCase(p.getCodiceAula())) {
            throw new DatiNonValidiException("La prenotazione è già nell'aula " + aula.getCodice() + ".");
        }

        String vecchiaAula = p.getCodiceAula();
        p.setCodiceAula(aula.getCodice());
        Conflitto c = controllo.verifica(p, true);
        if (c != null) {
            p.setCodiceAula(vecchiaAula);
            throw new ConflittoException(messaggioConflitto(c));
        }
        try {
            file.salva(archivio);
        } catch (IOException e) {
            p.setCodiceAula(vecchiaAula);
            throw new SalvataggioException("Errore durante il salvataggio del cambio aula.");
        }
    }

    /**
     * @brief Cancella una sola prenotazione e salva su file (UC3.6, FI3.10).
     *
     * Se fa parte di una serie, le altre occorrenze restano.
     *
     * @param id l'identificativo della prenotazione da cancellare
     * @throws SalvataggioException se il salvataggio su file non riesce (la prenotazione resta)
     */
    public void cancella(String id) throws SalvataggioException {
        Prenotazione p = archivio.trovaPrenotazione(id);
        if (p == null) {
            return;
        }
        archivio.rimuoviPrenotazione(p);
        try {
            file.salva(archivio);
        } catch (IOException e) {
            archivio.aggiungiPrenotazione(p);
            throw new SalvataggioException("Errore durante il salvataggio dopo la cancellazione.");
        }
    }

    /**
     * @brief Cancella le occorrenze future di una serie e salva su file (UC3.7, FI3.11).
     *
     * Sono "future" le occorrenze con data uguale o successiva a oggi;
     * quelle gia' passate restano nell'archivio.
     *
     * @param idSerie l'identificativo della serie
     * @throws SalvataggioException se il salvataggio su file non riesce (le occorrenze restano)
     */
    public void cancellaSerie(String idSerie) throws SalvataggioException {
        if (idSerie == null) {
            return;
        }
        LocalDate oggi = LocalDate.now();
        List<Prenotazione> daCancellare = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (idSerie.equals(p.getIdSerie()) && !p.getData().isBefore(oggi)) {
                daCancellare.add(p);
            }
        }
        if (daCancellare.isEmpty()) {
            return;
        }

        for (Prenotazione p : daCancellare) {
            archivio.rimuoviPrenotazione(p);
        }
        try {
            file.salva(archivio);
        } catch (IOException e) {
            for (Prenotazione p : daCancellare) {
                archivio.aggiungiPrenotazione(p);
            }
            throw new SalvataggioException("Errore durante il salvataggio dopo la cancellazione della serie.");
        }
    }

    /**
     * @brief Cerca le aule libere in una data e fascia oraria (UC3.4, FI3.6).
     *
     * Restituisce le aule agibili (FI1.9) che non hanno prenotazioni sovrapposte
     * alla fascia indicata, usando la stessa regola di ControlloSovrapposizioni:
     * per ogni aula si prova una prenotazione "di prova" e si chiede a verifica
     * se l'aula e' in conflitto.
     *
     * @param data   il giorno da controllare
     * @param inizio l'ora di inizio della fascia
     * @param fine   l'ora di fine della fascia
     * @return le aule libere, ordinate per codice; una lista vuota se non ce ne sono
     */
    public List<Aula> cercaAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine) {
        List<Aula> libere = new ArrayList<>();
        if (data == null || inizio == null || fine == null) {
            return libere;
        }
        for (Aula a : archivio.getAule()) {
            if (a.isAgibile()) {
                Prenotazione prova = new Prenotazione(a.getCodice(), null, null, null, data, inizio, fine);
                if (controllo.verifica(prova, true) == null) {
                    libere.add(a);
                }
            }
        }
        libere.sort((a1, a2) -> a1.getCodice().compareToIgnoreCase(a2.getCodice()));
        return libere;
    }

    /**
     * @brief Restituisce le prenotazioni, con filtro facoltativo per aula e per docente (UC3.5).
     *
     * Ordine: data, ora di inizio e, a parita', codice dell'aula (FI3.7).
     *
     * @param filtroAula    codice dell'aula da mostrare (FI3.8), oppure null per tutte
     * @param filtroDocente e-mail del docente da mostrare (FI3.9), oppure null per tutti
     * @return le prenotazioni corrispondenti, nell'ordine indicato; una lista vuota se non ce ne sono
     */
    public List<Prenotazione> elenca(String filtroAula, String filtroDocente) {
        List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            boolean aulaOk = filtroAula == null || filtroAula.equalsIgnoreCase(p.getCodiceAula());
            boolean docenteOk = filtroDocente == null || filtroDocente.equalsIgnoreCase(p.getEmailDocente());
            if (aulaOk && docenteOk) {
                risultati.add(p);
            }
        }
        // Comparator come lambda: data, poi ora di inizio, poi codice dell'aula
        risultati.sort((p1, p2) -> {
            int confronto = p1.getData().compareTo(p2.getData());
            if (confronto != 0) {
                return confronto;
            }
            confronto = p1.getInizio().compareTo(p2.getInizio());
            if (confronto != 0) {
                return confronto;
            }
            return p1.getCodiceAula().compareToIgnoreCase(p2.getCodiceAula());
        });
        return risultati;
    }

    /**
     * @brief Controlla i dati di una prenotazione (ED3.1, ED3.2, FI1.9).
     * @param p la prenotazione da controllare
     * @throws DatiNonValidiException con un messaggio che dice cosa non va
     */
    private void validaDati(Prenotazione p) throws DatiNonValidiException {
        if (p == null) {
            throw new DatiNonValidiException("Dati della prenotazione mancanti.");
        }
        if (vuoto(p.getCodiceAula()) || vuoto(p.getEmailDocente()) || p.getTipo() == null
                || vuoto(p.getNomeAttivita()) || p.getData() == null
                || p.getInizio() == null || p.getFine() == null) {
            throw new DatiNonValidiException("Compila tutti i campi della prenotazione.");
        }

        Aula aula = archivio.trovaAula(p.getCodiceAula().trim());
        if (aula == null) {
            throw new DatiNonValidiException("L'aula " + p.getCodiceAula() + " non esiste.");
        }
        if (!aula.isAgibile()) {
            throw new DatiNonValidiException("L'aula " + aula.getCodice() + " non è agibile.");
        }
        if (archivio.trovaDocente(p.getEmailDocente().trim()) == null) {
            throw new DatiNonValidiException("Il docente " + p.getEmailDocente() + " non esiste.");
        }

        LocalTime inizio = p.getInizio();
        LocalTime fine = p.getFine();
        if (inizio.getMinute() != 0 || inizio.getSecond() != 0
                || fine.getMinute() != 0 || fine.getSecond() != 0) {
            throw new DatiNonValidiException("Inizio e fine devono essere a ore intere (es. 09:00).");
        }
        if (inizio.isBefore(PRIMA_ORA) || fine.isAfter(ULTIMA_ORA)) {
            throw new DatiNonValidiException("L'orario deve essere compreso tra le 08:00 e le 20:00.");
        }
        if (!fine.isAfter(inizio)) {
            throw new DatiNonValidiException("L'ora di fine deve venire dopo l'ora di inizio.");
        }
    }

    /**
     * @brief Rifiuta le date passate e, per oggi, le ore gia' passate (ED3.3).
     * @param data   la data della prenotazione
     * @param inizio l'ora di inizio
     * @throws DatiNonValidiException se data o ora sono gia' passate
     */
    private void controllaNonPassata(LocalDate data, LocalTime inizio) throws DatiNonValidiException {
        LocalDate oggi = LocalDate.now();
        if (data.isBefore(oggi)) {
            throw new DatiNonValidiException("Non si può prenotare in una data passata.");
        }
        if (data.equals(oggi) && inizio.isBefore(LocalTime.now())) {
            throw new DatiNonValidiException("L'ora di inizio di oggi è già passata.");
        }
    }

    /**
     * @brief Scrive il messaggio per l'utente su un conflitto trovato.
     * @param c il conflitto restituito da ControlloSovrapposizioni
     * @return ad esempio "L'aula A1 è già occupata il 14/12/2026 dalle 09:00 alle 11:00."
     */
    private String messaggioConflitto(Conflitto c) {
        Prenotazione altra = c.getPrenotazione();
        String quando = " il " + altra.getData().format(FORMATO_DATA)
                + " dalle " + altra.getInizio() + " alle " + altra.getFine();
        if (c.isSullAula()) {
            return "L'aula " + altra.getCodiceAula() + " è già occupata" + quando
                    + " (" + altra.getNomeAttivita() + ").";
        }
        return "Il docente " + altra.getEmailDocente() + " è già impegnato" + quando
                + " in aula " + altra.getCodiceAula() + ".";
    }

    /**
     * @brief Dice se un testo e' null o fatto solo di spazi.
     * @param testo il testo da controllare
     * @return true se e' vuoto
     */
    private boolean vuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }
}
