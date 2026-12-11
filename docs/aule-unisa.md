# Aule del campus di Fisciano

Il file `src/main/resources/it/unisa/g14/archivio/aule-unisa.json` contiene 202 aule del campus di Fisciano,
nello stesso formato di `archivio.json` (`aule`, `docenti` e `prenotazioni`; docenti e prenotazioni sono vuoti).

**Quando si usa:** al primo avvio. Se nella cartella da cui si avvia il programma non c'è ancora
`archivio.json`, `ArchivioFile.carica()` parte da queste aule invece che da un archivio vuoto
(`Main` crea `ArchivioFile` con la risorsa `"aule-unisa.json"`). Il file è dentro il jar, quindi
funziona anche con `prenotazione-aule.jar`. Se `archivio.json` esiste già non si usa:
restano i dati del Gestore.

**Da dove vengono:** dalle planimetrie del sito UniShit (`src/three/interiors/fisciano.json`,
versione dell'11/12/2026): ogni stanza di tipo "aula" con un nome, con edificio e piano.
Le stanze senza nome sono state scartate. Le aule disegnate due volte (Aula SSC 8 in C) o su più piani
(Aula Magna in A2) compaiono una volta sola, al piano più basso.

**Campi:**
- `codice`: sigla dell'edificio + nome abbreviato (es. `B1-5` per l'Aula 5 di B1, `D-LABA` per il
  Laboratorio A di D); se il nome è già un codice (es. `B2PTE017`) si usa quello.
- `nome`, `edificio` (sigla, es. `F3`), `piano` (0 = piano terra, -1 = seminterrato).
- `capienza`: **stima, non dato ufficiale**. Si calcola dalla superficie della stanza nella
  planimetria: circa 1 posto ogni 1,4 m², arrotondato a 5, minimo 10. Le capienze vere
  si correggono dalla scheda Aule. L'Aula Magna di A2 (140) è sottostimata: occupa tre piani.
- `agibile`: sempre `true`.

**Per ripartire da zero** con le sole aule del campus: chiudere il programma e cancellare (o rinominare)
`archivio.json` nella cartella da cui lo si avvia.
