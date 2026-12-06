# Documento di design (SDD)

Progetto: Prenotazione Aule - Gruppo 14
Versione: 0.1 (bozza)
Data di consegna: 07/12/2026
Documento dei requisiti di riferimento: SRS v1.7 (`docs/requisiti/`)

## Chi scrive cosa

| Parte | Responsabile |
|---|---|
| Aule e docenti (UC1, UC2) | Vito |
| Prenotazioni e sovrapposizioni (UC3) | Alessandro |
| Archivio, formato del file, avvio (UC4.1) | Alesio |
| Interfaccia utente, integrazione e revisione finale | Antonio |

## 1. Architettura

### 1.1 Struttura generale
Da compilare: moduli, package, responsabilità di ciascuno e dipendenze tra loro.
Scelta dell'architettura (per esempio MVC) e motivo.

Package previsti (da confermare in riunione):

| Package | Responsabilità |
|---|---|
| `it.unisa.g14.model` | Da compilare |
| `it.unisa.g14.service` | Da compilare |
| `it.unisa.g14.storage` | Da compilare |
| `it.unisa.g14.ui` | Da compilare |

Diagramma dei package:

![Diagramma dei package](img/package.png)

Il codice è diviso in cinque package sotto `it.unisa.g14` (`gui`, `servizi`, `modello`, `archivio`, `eccezioni`) più la classe `Main`.
Le dipendenze vanno in una sola direzione: `gui` → `servizi` → `archivio` → `modello`; nessun package dipende da `gui`.
Solo `gui` (e `Main`) usano JavaFX e solo `archivio` usa Jackson. Sorgente: `uml/package.puml`.

### 1.2 Scelte tecniche
- Linguaggio e build: Java 17, Maven (vincolo NF2.1)
- Interfaccia grafica: da decidere (Swing o JavaFX)
- Formato del file dati (assunzione A9): da decidere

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
| Da compilare | | | |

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

## 4. Interfaccia utente

Mock-up delle schermate principali (sezioni Aule, Docenti, Prenotazioni, finestre di inserimento e conferma).

| Schermata | Requisiti collegati | File |
|---|---|---|
| Finestra principale | IU1.2, IU1.3 | `img/mockup-principale.png` |
| Da aggiungere | | |

## 5. Tracciabilità

Dopo il design va aggiornata la tabella di tracciabilità dell'SRS, colonna "Componenti (package/classi/metodi)".
Se i requisiti cambiano rispetto alla v1.7, aggiornare e ricaricare l'SRS.

## 6. Cambiamenti rispetto ai requisiti

Elenco dei cambiamenti decisi durante il design (servono anche per la presentazione).

| Data | Cambiamento | Motivo |
|---|---|---|
| | | |
