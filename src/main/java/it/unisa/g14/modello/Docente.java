package it.unisa.g14.modello;

/**
 * @brief classe per determinare le caratteristiche del docente.
 * @author Vito Vecchio
 */

public class Docente{
    private String email;
    private String nome;
    private String cognome;
    
    /**
     * @brief costruttore vuoto richiesto per JSON.
     */
    public Docente(){}
    
    /**
     * @brief definisce un primo docente con email, nome e cognome.
     * @param email del docente.
     * @param nome del docente.
     * @param cognome del docente.
     */
    public Docente(String email, String nome, String cognome){
        this.email=email;
        this.nome=nome;
        this.cognome=cognome;
    }
    
    /**
     * @brief restituisce l'email del docente univoca e non modificabile.
     * @return email
     */
    public String getEmail(){return email;}
    
    /**
     * @brief restituisce il nome del docente.
     * @return nome docente.
     */
    public String getNome(){return nome;}
    
    /**
     * @brief imposta il nuovo nome del docente.
     * @param nome nuovo nome.
     */
    public void setNome(String nome){this.nome=nome;}
    
    /**
     * @brief restituisce il cognome del docente
     * @return cognome docente.
     */
    public String getCognome(){return cognome;}
    
    /**
     * @brief imposta nuovo cognome del docente.
     * @param cognome nuovo cognome.
     */
    public void setCognome(String cognome){this.cognome=cognome;}

    /**
     * @brief due docenti sono uguali se hanno la stessa email (maiuscole e minuscole non contano).
     * @param obj l'oggetto da confrontare.
     * @return true se obj è un docente con la stessa email.
     */
    @Override
    public boolean equals(Object obj){
        if(this == obj)
            return true;
        if(!(obj instanceof Docente))
            return false;
        Docente other = (Docente) obj;
        if(email == null)
            return other.email == null;
        return email.equalsIgnoreCase(other.email);
    }

    /**
     * @brief coerente con equals: docenti con la stessa email hanno lo stesso hashCode.
     * @return l'hashCode dell'email in minuscolo.
     */
    @Override
    public int hashCode(){
        if(email == null)
            return 0;
        return email.toLowerCase().hashCode();
    }

    /**
     * @brief testo mostrato nelle ComboBox della GUI, ad esempio "Rossi Mario".
     * @return cognome e nome del docente.
     */
    @Override
    public String toString(){
        return cognome + " " + nome;
    }
}