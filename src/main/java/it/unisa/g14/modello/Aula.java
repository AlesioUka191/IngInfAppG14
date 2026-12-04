package it.unisa.g14.modello;
/**
 * @brief rappresenta un'aula universitaria prenotabile.
 * @author vtvcc
 */

public class Aula {
    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private boolean agibile;
    
    /**
    *@brief costruttore vuoto richiesto per la serializzazione JSON (Jackson).
    */
    public Aula(){}
    
    
    /**
    *@brief definisce una prima aula, impostata inizialmente come agibile.
    *@param codice identificativo univoco dell'aula.
    *@param nome nome dell'aula.
    *@param edificio edificio in cui si trova l'aula.
    *@param piano piano dell'edificio.
    *@param capienza numero massimo di posti.
    */
    public Aula(String codice, String nome, String edificio, int piano, int capienza){
        this.codice=codice;
        this.capienza=capienza;
        this.nome=nome;
        this.piano=piano;
        this.edificio=edificio;
        this.agibile=true;
    }
    
    /**
    *@brief restituisce il codice univoco dell'aula.
    *@return il codice univoco
    */
    public String getCodice(){return codice;}
    
    /**
    *@brief restituisce la capienza massima dell'aula.
    *@return capienza massima.
    */
    public int getCapienza(){return capienza;}
    
    /**
    *@brief selezione della capienza massima dell'aula.
    *@param capienza nuova capienza dell'aula. 
    */
    public void setCapienza(int capienza){this.capienza=capienza;}
    
    /**
    *@brief restituisce il nome dell'aula.
    *@return nome.
    */
    public String getNome(){return nome;}
    
    /**
    *@brief imposta il nuovo nome dell'aula.
    *@param nome nome nuovo dell'aula.
    */
    public void setNome(String nome){this.nome=nome;}
    
    /**
    *@brief restituisce l'edificio.
    *@return edificio.
    */
    public String getEdificio(){return edificio;}
    
    /**
    *@brief imposta il nuovo edificio.
    *@param edificio edificio nuovo.
    */
    public void setEdificio(String edificio){this.edificio=edificio;}
    
    
    /**
    *@brief restituisce il piano dell'aula.
    *@return piano.
    */
    public int getPiano(){return piano;}
    
    /**
    *@brief imposta il piano dell'aula.
    *@param piano nuovo piano dell'edificio.
    */
    public void setPiano(int piano){this.piano=piano;}
    
    /**
    *@brief restituisce se l'aula è agibile.
    *@return agibile.
    */
    public boolean isAgibile(){return agibile;}
    
    /**
    *@brief imposta il nuovo stato di agibilità dell'aula.
    *@param agibile agibile o no.
    */
    public void setAgibile(boolean agibile){this.agibile=agibile;}
    
    
}