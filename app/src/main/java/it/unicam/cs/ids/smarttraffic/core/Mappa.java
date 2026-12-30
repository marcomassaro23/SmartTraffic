package it.unicam.cs.ids.smarttraffic.core;

import java.util.List;

public record Mappa(String dati, List<TrattoStradale> tratti, List<Chiusura> chiusure, List<Avviso> avvisi) {

    public Mappa(String dati, List<TrattoStradale> tratti) {
        this(dati, tratti, List.of(), List.of());
    }
}