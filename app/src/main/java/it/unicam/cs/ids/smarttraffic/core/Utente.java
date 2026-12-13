package it.unicam.cs.ids.smarttraffic.core;

import lombok.Getter;

// TODO(Marco): base minima, da allineare con le classi del dominio
@Getter
public abstract class Utente {
    private final String nome;
    protected Utente(String nome) { this.nome = nome; }
}
