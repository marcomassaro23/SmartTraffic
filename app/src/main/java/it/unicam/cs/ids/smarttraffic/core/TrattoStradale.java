package it.unicam.cs.ids.smarttraffic.core;

import lombok.Getter;

@Getter
public class TrattoStradale {
    private final String nome;

    public TrattoStradale(String nome) {
        this.nome = nome;
    }
}
