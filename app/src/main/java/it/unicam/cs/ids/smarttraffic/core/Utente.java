package it.unicam.cs.ids.smarttraffic.core;

// TODO(Marco): base minima, da allineare con le classi del dominio
public abstract class Utente {
    private final String nome;
    protected Utente(String nome) { this.nome = nome; }
    public String getNome() { return nome; }
}
