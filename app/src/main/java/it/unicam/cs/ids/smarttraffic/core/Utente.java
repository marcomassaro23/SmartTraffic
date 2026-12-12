package it.unicam.cs.ids.smarttraffic.core;

public abstract class Utente {
    private final String nome;
    protected Utente(String nome) { this.nome = nome; }
    public String getNome() { return nome; }
}
