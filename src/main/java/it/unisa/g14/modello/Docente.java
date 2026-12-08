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


    public void setCognomme() {
        
    }
}