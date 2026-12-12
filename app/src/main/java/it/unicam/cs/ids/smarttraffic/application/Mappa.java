package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;

import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

public record Mappa(String dati, List<TrattoStradale> tratti) {}
