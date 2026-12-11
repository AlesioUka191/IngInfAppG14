# dati

## aule-unisa.json

202 aule del campus di Fisciano, nello stesso formato di `archivio.json`
(`aule`, `docenti` e `prenotazioni`; docenti e prenotazioni sono vuoti).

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
  si correggono dalla scheda Aule.
- `agibile`: sempre `true`.

**Come usarlo:**
- archivio nuovo: chiudere il programma e copiare `aule-unisa.json` come `archivio.json` nella
  cartella da cui si avvia il programma;
- archivio esistente: le aule vanno aggiunte alla lista `aule` di `archivio.json`, saltando i codici
  già presenti.
