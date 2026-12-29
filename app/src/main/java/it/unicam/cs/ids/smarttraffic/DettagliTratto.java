package it.unicam.cs.ids.smarttraffic;

import java.util.List;

public record DettagliTratto(StatoTratto stato, List<Chiusura> chiusure, List<Avviso> avvisi) {}
