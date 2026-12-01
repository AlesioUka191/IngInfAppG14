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

Diagramma dei package: `img/package.png` (da inserire)

### 1.2 Scelte tecniche
- Linguaggio e build: Java 17, Maven (vincolo NF2.1)
- Interfaccia grafica: da decidere (Swing o JavaFX)
- Formato del file dati (assunzione A9): da decidere

## 2. Modello statico

### 2.1 Diagramma delle classi
Diagramma generale: `img/classi.png` (da inserire)

### 2.2 Descrizione delle classi
Per ogni classe: responsabilità, attributi principali, metodi pubblici, collegamento con i requisiti.

| Classe | Package | Responsabilità | Requisiti collegati |
|---|---|---|---|
| Da compilare | | | |

### 2.3 Commenti sul design
Obbligatorio. Commentare:
- **Coesione:** da compilare
- **Accoppiamento:** da compilare
- **Astrazione e assenza di duplicazioni:** da compilare
- **Principi di buona progettazione applicati:** da compilare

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
