# Documento di design (SDD)

Progetto: Prenotazione Aule - Gruppo 14
Versione: 0.1 (bozza)
Data di consegna: 07/12/2026
Documento dei requisiti di riferimento: SRS v2.0.2 (`docs/requisiti/`)

## Chi scrive cosa

| Parte | Responsabile |
|---|---|
| Aule e docenti (UC1, UC2) | Vito |
| Prenotazioni e sovrapposizioni (UC3) | Alessandro |
| Archivio, formato del file, avvio (UC4.1) | Alesio |
| Interfaccia utente, integrazione e revisione finale | Antonio |

## 1. Architettura

### 1.1 Struttura generale
L'applicazione è un unico programma desktop Java, organizzato a strati: presentazione (`gui`), logica applicativa (`servizi`), dati (`modello` e `archivio`).
È un'architettura di tipo MVC: il **Model** sono le classi di `modello` tenute in memoria da `Archivio`; la **View** sono i file FXML in `src/main/resources/it/unisa/g14/gui/`; i **Controller** sono le classi di `gui`, che non contengono regole ma chiamano i servizi.
Il motivo della scelta è tenere separate grafica, regole e salvataggio: ogni membro del gruppo lavora su un package, e le regole (validazione, sovrapposizioni) si possono verificare senza aprire la grafica.

Package del progetto:

| Package | Responsabilità |
|---|---|
| `it.unisa.g14.modello` | Dati del dominio: `Aula`, `Docente`, `Prenotazione` e l'enum `TipoAttivita`; solo campi, getter e pochi setter, nessun controllo. |
| `it.unisa.g14.archivio` | Dati in memoria e persistenza: `Archivio` contiene le liste di aule, docenti e prenotazioni; `ArchivioFile` le legge e le salva nel file JSON con Jackson. |
| `it.unisa.g14.servizi` | Logica applicativa: `ServizioAule`, `ServizioDocenti`, `ServizioPrenotazioni` controllano i dati, modificano l'archivio e salvano; `ControlloSovrapposizioni` e `Conflitto` gestiscono le sovrapposizioni. |
| `it.unisa.g14.eccezioni` | Errori segnalati dai servizi alla grafica: `DatiNonValidiException` (dati errati) e `ConflittoException` (aula o docente già occupati). |
| `it.unisa.g14.gui` | Controller JavaFX: `FinestraPrincipale` e i pannelli `PannelloAule`, `PannelloDocenti`, `PannelloPrenotazioni`, uno per scheda. |
| `it.unisa.g14` | `Main`: avvia JavaFX e apre la finestra principale. |

Diagramma dei package:

![Diagramma dei package](img/package.png)

Il codice è diviso in cinque package sotto `it.unisa.g14` (`gui`, `servizi`, `modello`, `archivio`, `eccezioni`) più la classe `Main`.
Le dipendenze vanno in una sola direzione: `gui` → `servizi` → `archivio` → `modello`; nessun package dipende da `gui`.
Solo `gui` (e `Main`) usano JavaFX e solo `archivio` usa Jackson. Sorgente: `uml/package.puml`.

### 1.2 Scelte tecniche
- Linguaggio e build: Java 17, Maven (vincolo NF2.1)
- Interfaccia grafica: JavaFX 17, con le schermate descritte in file FXML (`FinestraPrincipale.fxml` e un FXML per pannello)
- Formato del file dati (assunzione A9): file JSON (`archivio.json`), letto e scritto con la libreria Jackson (modulo `JavaTimeModule` per date e ore); prima di ogni salvataggio si fa una copia `archivio.json.bak`

## 2. Modello statico

### 2.1 Diagramma delle classi
Diagramma generale:

![Diagramma delle classi](img/classi.png)

Il diagramma riporta tutte le classi presenti in `src/main/java` con i loro campi e i metodi pubblici.
`Archivio` contiene (composizione) le liste di `Aula`, `Docente` e `Prenotazione`; i tre servizi usano `Archivio` per i dati e `ArchivioFile` per il salvataggio, e lanciano `DatiNonValidiException` o `ConflittoException`.
I pannelli della `gui` conoscono solo i servizi; `ServizioPrenotazioni` delega il controllo delle sovrapposizioni a `ControlloSovrapposizioni`, che restituisce un `Conflitto`. Sorgente: `uml/classi.puml`.

### 2.2 Descrizione delle classi
Per ogni classe: responsabilità, attributi principali, metodi pubblici, collegamento con i requisiti.

| Classe | Package | Responsabilità | Requisiti collegati |
|---|---|---|---|
| `Aula` | modello | Dati di un'aula: codice (chiave, senza setter), nome, edificio, piano, capienza, agibilità. | UC1 |
| `Docente` | modello | Dati di un docente: e-mail (chiave, senza setter), nome, cognome. | UC2 |
| `Prenotazione` | modello | Aula (codice) e docente (e-mail) prenotati, tipo e nome dell'attività, data, ora di inizio e fine, `idSerie` per le serie ricorrenti; id generato con UUID. | ED3.1, ED3.5, UC3.8 |
| `TipoAttivita` | modello | Enum dei tipi di attività: `LEZIONE`, `ESAME`, `SEMINARIO`, `LABORATORIO`, `ALTRO`. | ED3.1 |
| `Archivio` | archivio | Contiene le liste di aule, docenti e prenotazioni; cerca per chiave (`trovaAula`, `trovaDocente`, `trovaPrenotazione`) senza distinguere maiuscole e minuscole. | A10 |
| `ArchivioFile` | archivio | Carica e salva l'archivio nel file JSON (`carica`, `salva`); copia `.bak` prima di salvare; rinomina il file danneggiato e lo segnala (`fileEraDanneggiato`). | UC4.1, NF1.1–NF1.6 |
| `ServizioAule` | servizi | Inserimento, modifica, cancellazione, elenco, ricerca per testo e per capienza delle aule; stato di agibilità. | UC1, FI1.1, FI1.3 |
| `ServizioDocenti` | servizi | Inserimento, modifica, cancellazione, elenco ordinato per cognome e nome, ricerca dei docenti. | UC2, FI2.4, A10 |
| `ServizioPrenotazioni` | servizi | Inserimento singolo e ricorrente "tutto o niente", cambio aula, cancellazione singola e della serie, ricerca delle aule libere, elenco con filtri. | UC3.1–UC3.8 |
| `ControlloSovrapposizioni` | servizi | `verifica(p, soloAula)`: cerca il primo conflitto prima sull'aula e poi sul docente, con la regola `inizioA < fineB` e `inizioB < fineA` nella stessa data. | UC3.3, FI3.3, FI3.4 |
| `Conflitto` | servizi | Risultato immutabile di `verifica`: se il conflitto è sull'aula o sul docente e con quale prenotazione. | UC3.3 |
| `DatiNonValidiException` | eccezioni | Eccezione controllata per dati mancanti o non validi; il messaggio si mostra all'utente. | ED3.1–ED3.4 |
| `ConflittoException` | eccezioni | Eccezione controllata per aula o docente già occupati; per una serie elenca tutte le date in conflitto. | FI3.3–FI3.5 |
| `FinestraPrincipale` | gui | Controller della finestra con le tre schede; `initServizi` passa i servizi ai pannelli. | IU1.2, IU1.3 |
| `PannelloAule`, `PannelloDocenti`, `PannelloPrenotazioni` | gui | Controller delle schede: leggono i campi, chiamano il servizio e mostrano tabella o messaggio di errore. | UC1, UC2, UC3 |
| `Main` | it.unisa.g14 | Avvia JavaFX e carica `FinestraPrincipale.fxml`. | UC4.1 |

### 2.3 Commenti sul design
Obbligatorio. Commentare:
- **Coesione:** ogni package ha un solo compito.
  - `modello` (`Aula`, `Docente`, `Prenotazione`, `TipoAttivita`) contiene solo i dati del dominio, con getter e pochi setter; non fa controlli né salvataggi.
  - `archivio` tiene i dati in memoria (`Archivio`: le tre liste e la ricerca per chiave) e li rende persistenti (`ArchivioFile`: lettura e scrittura del file JSON, copia `.bak`, gestione del file danneggiato).
  - `servizi` contiene la logica applicativa: un servizio per entità (`ServizioAule`, `ServizioDocenti`, `ServizioPrenotazioni`) più `ControlloSovrapposizioni`, che fa solo il controllo dei conflitti e lo restituisce come `Conflitto`.
  - `eccezioni` raccoglie gli errori che la logica segnala all'interfaccia (`DatiNonValidiException`, `ConflittoException`).
  - `gui` contiene solo i controller JavaFX (`FinestraPrincipale` e un pannello per scheda): leggono i campi, chiamano un servizio e mostrano il risultato o l'errore.
- **Accoppiamento:** le dipendenze vanno in una sola direzione.
  - La `gui` usa i servizi e le classi del `modello`; i servizi non conoscono la `gui` e comunicano gli errori solo con le eccezioni, quindi la grafica si può cambiare senza toccare la logica.
  - I servizi dipendono da `Archivio` (dati in memoria) e da `ArchivioFile` (salvataggio), che ricevono nel costruttore; `ServizioPrenotazioni` dipende anche da `ControlloSovrapposizioni`.
  - Solo `ArchivioFile` conosce il formato JSON e la libreria Jackson: se cambia il formato del file cambia una sola classe.
  - `Prenotazione` fa riferimento ad aula e docente con il codice e l'e-mail, non con gli oggetti: il modello resta semplice e il file non duplica i dati.
- **Astrazione e assenza di duplicazioni:** la regola di sovrapposizione (stessa data e `inizioA < fineB` e `inizioB < fineA`) è scritta una sola volta, in `ControlloSovrapposizioni`, ed è usata per l'inserimento singolo, per ogni data di una serie e per il cambio aula. Una serie ricorrente non è una classe a parte ma un insieme di `Prenotazione` con lo stesso `idSerie`. La ricerca per chiave (`trovaAula`, `trovaDocente`, `trovaPrenotazione`) è solo in `Archivio`.
- **Principi di buona progettazione applicati:**
  - separazione tra presentazione (`gui`), logica (`servizi`) e dati (`modello`, `archivio`);
  - information hiding: tutti i campi sono privati; il codice dell'aula, l'e-mail del docente e l'id della prenotazione non hanno setter, quindi una chiave non si può cambiare dopo la creazione;
  - principio di singola responsabilità: per esempio `ArchivioFile` si occupa solo del file e `ControlloSovrapposizioni` solo dei conflitti;
  - eccezioni dedicate e controllate, con un messaggio già pronto per l'utente, invece di valori di ritorno speciali.
- **Punti deboli:**
  - `ServizioPrenotazioni` ha molti metodi pubblici (inserimento singolo e ricorrente, cambio aula, due tipi di cancellazione, aule libere, elenco): è la classe meno coesa e, se cresce ancora, andrà divisa.
  - Tutti i servizi dipendono direttamente dalla classe concreta `Archivio` e ne modificano le liste: un cambiamento di `Archivio` tocca tutti i servizi, e nei test non si può sostituire con un'implementazione finta senza un'interfaccia.

## 3. Modello dinamico

Un diagramma di sequenza per le interazioni più significative, con un breve commento ciascuno.

| Diagramma | Caso d'uso | Responsabile | File |
|---|---|---|---|
| Cercare un'aula | UC1.5 | Vito | `img/seq-cercare-aula.png` |
| Inserire una prenotazione ricorrente | UC3.2 | Alessandro | `img/seq-prenotazione-ricorrente.png` |
| Verificare le sovrapposizioni | UC3.3 | Alessandro | `img/seq-sovrapposizioni.png` |
| Avviare l'applicazione | UC4.1 | Alesio | `img/seq-avvio.png` |

### 3.1 Avviare l'applicazione (UC4.1)

![Avviare l'applicazione](img/seq-avvio.png)

`Main` crea `ArchivioFile` e chiama `carica()`, che restituisce l'archivio letto dal file oppure un archivio vuoto se il file manca o è danneggiato; poi crea `ControlloSovrapposizioni` e i tre servizi sullo stesso archivio e li passa a `FinestraPrincipale.initServizi`.
È la sequenza prevista dalle firme dei metodi: oggi `Main.start` carica solo `FinestraPrincipale.fxml`, la creazione di archivio e servizi va aggiunta entro il 14/12. Sorgente: `uml/seq-avvio.puml`.

### 3.2 Cercare un'aula (UC1.5)

![Cercare un'aula](img/seq-cercare-aula.png)

Il Gestore scrive un testo o una capienza minima e preme "Cerca": `PannelloAule.onCerca()` chiama `ServizioAule.cerca(testo)` oppure `cercaPerCapienza(minima)`, che filtrano le aule lette da `Archivio.getAula()`.
Il pannello mostra in tabella la lista restituita; "Mostra tutte" chiama invece `ServizioAule.elenco()`. Sorgente: `uml/seq-cercare-aula.puml`.

### 3.3 Inserire una prenotazione ricorrente (UC3.2)

![Inserire una prenotazione ricorrente](img/seq-prenotazione-ricorrente.png)

`ServizioPrenotazioni.inserisciSerie(prima, termine)` prima controlla tutte le date, una ogni 7 giorni, con `ControlloSovrapposizioni.verifica(occorrenza, false)`, senza modificare niente; se anche una sola data è in conflitto lancia `ConflittoException` con l'elenco di tutte le date (tutto o niente, A5, FI3.5).
Solo se non ci sono conflitti assegna lo stesso `idSerie` a tutte le occorrenze, le aggiunge all'archivio e salva; se il salvataggio fallisce le rimuove, così memoria e file restano uguali. Sorgente: `uml/seq-prenotazione-ricorrente.puml`.

### 3.4 Verificare le sovrapposizioni (UC3.3)

![Verificare le sovrapposizioni](img/seq-sovrapposizioni.png)

`ControlloSovrapposizioni.verifica(p, soloAula)` scorre le prenotazioni dell'archivio, salta quella con lo stesso id di `p` e cerca prima un conflitto sull'aula e poi, se `soloAula` è falso, sul docente; restituisce un `Conflitto` oppure `null`.
Due prenotazioni si sovrappongono se hanno la stessa data e `inizioA < fineB` e `inizioB < fineA`: per esempio 09–11 e 11–13 non si sovrappongono. Sorgente: `uml/seq-sovrapposizioni.puml`.

## 4. Interfaccia utente

Mock-up delle schermate principali (sezioni Aule, Docenti, Prenotazioni, finestre di inserimento e conferma).

| Schermata | Requisiti collegati | File |
|---|---|---|
| Finestra principale | IU1.2, IU1.3 | `img/mockup-principale.png` |

![Finestra principale](img/mockup-principale.png)

La finestra ha tre schede (Aule, Docenti, Prenotazioni); il mock-up mostra la scheda Aule, ricavata da `FinestraPrincipale.fxml` e `PannelloAule.fxml`: in alto la ricerca per testo e capienza minima, al centro la tabella delle aule, in basso i campi e i pulsanti Inserisci, Modifica, Pulisci campi e Cancella. I dati in tabella sono di esempio.
Le schede Docenti e Prenotazioni hanno la stessa struttura (ricerca o filtri in alto, tabella al centro, modulo in basso); la scheda Prenotazioni aggiunge "Aule libere...", la ripetizione settimanale fino a una data termine e i pulsanti Cambia aula e Cancella serie. Sorgente: `uml/mockup-principale.puml`.

## 5. Tracciabilità

Dopo il design va aggiornata la tabella di tracciabilità dell'SRS, colonna "Componenti (package/classi/metodi)".
Se i requisiti cambiano rispetto alla v2.0.2, aggiornare e ricaricare l'SRS.

Collegamento tra i casi d'uso dell'SRS e le classi/metodi che li realizzano (ricavato dal codice; i nomi dei package sono relativi a `it.unisa.g14`):

| Caso d'uso | Componenti (package/classi/metodi) |
|---|---|
| UC1.1 Inserire un'aula | `servizi.ServizioAule.inserisci`, `modello.Aula(codice, nome, edificio, piano, capienza)`, `gui.PannelloAule.onInserisci` |
| UC1.2 Modificare un'aula | `servizi.ServizioAule.modifica`, `servizi.ServizioAule.setAgibile`, `gui.PannelloAule.onModifica` |
| UC1.3 Cancellare un'aula | `servizi.ServizioAule.cancella`, `gui.PannelloAule.onCancella` |
| UC1.4 Visualizzare l'elenco delle aule | `servizi.ServizioAule.elenco`, `gui.PannelloAule.onMostraTutte` |
| UC1.5 Cercare un'aula | `servizi.ServizioAule.cerca`, `servizi.ServizioAule.cercaPerCapienza`, `gui.PannelloAule.onCerca` |
| UC2.1 Inserire un docente | `servizi.ServizioDocenti.inserisci`, `gui.PannelloDocenti.onInserisci` |
| UC2.2 Modificare un docente | `servizi.ServizioDocenti.modifica`, `gui.PannelloDocenti.onModifica` |
| UC2.3 Cancellare un docente | `servizi.ServizioDocenti.cancella`, `gui.PannelloDocenti.onCancella` |
| UC2.4 Visualizzare l'elenco dei docenti | `servizi.ServizioDocenti.elenco`, `gui.PannelloDocenti.onMostraTutti` |
| UC2.5 Cercare un docente | `servizi.ServizioDocenti.cerca`, `gui.PannelloDocenti.onCerca` |
| UC3.1 Inserire una prenotazione singola | `servizi.ServizioPrenotazioni.inserisci`, `gui.PannelloPrenotazioni.onInserisci` |
| UC3.2 Inserire una prenotazione ricorrente | `servizi.ServizioPrenotazioni.inserisciSerie`, `modello.Prenotazione.setIdSerie`, `gui.PannelloPrenotazioni.onInserisci` |
| UC3.3 Verificare le sovrapposizioni | `servizi.ControlloSovrapposizioni.verifica`, `servizi.ControlloSovrapposizioni.siSovrappongono`, `servizi.Conflitto`, `eccezioni.ConflittoException` |
| UC3.4 Cercare le aule disponibili | `servizi.ServizioPrenotazioni.cercaAuleLibere`, `gui.PannelloPrenotazioni.onAuleLibere` |
| UC3.5 Visualizzare le prenotazioni | `servizi.ServizioPrenotazioni.elenca`, `gui.PannelloPrenotazioni.onMostraTutte` |
| UC3.6 Cancellare una prenotazione | `servizi.ServizioPrenotazioni.cancella`, `gui.PannelloPrenotazioni.onCancella` |
| UC3.7 Cancellare una serie ricorrente | `servizi.ServizioPrenotazioni.cancellaSerie`, `gui.PannelloPrenotazioni.onCancellaSerie` |
| UC3.8 Cambiare l'aula di una prenotazione | `servizi.ServizioPrenotazioni.cambiaAula`, `servizi.ControlloSovrapposizioni.verifica` (con `soloAula = true`), `modello.Prenotazione.setCodiceAula`, `gui.PannelloPrenotazioni.onCambiaAula` |
| UC4.1 Avviare l'applicazione | `Main.start`, `archivio.ArchivioFile.carica`, `archivio.ArchivioFile.fileEraDanneggiato`, `archivio.Archivio()` |

## 6. Cambiamenti rispetto ai requisiti

Elenco dei cambiamenti decisi durante il design (servono anche per la presentazione).

| Data | Cambiamento | Motivo |
|---|---|---|
| | | |
