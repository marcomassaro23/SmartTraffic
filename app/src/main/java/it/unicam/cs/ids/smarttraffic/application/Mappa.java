package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;

import it.unicam.cs.ids.smarttraffic.core.Avviso;
import it.unicam.cs.ids.smarttraffic.core.Chiusura;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

public record Mappa(String dati, List<TrattoStradale> tratti, List<Chiusura> chiusure, List<Avviso> avvisi) {

    public Mappa(String dati, List<TrattoStradale> tratti) {
        this(dati, tratti, List.of(), List.of());
    }
}