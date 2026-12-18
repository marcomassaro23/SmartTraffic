package it.unicam.cs.ids.smarttraffic.application;


import java.util.List;

import it.unicam.cs.ids.smarttraffic.core.Avviso;
import it.unicam.cs.ids.smarttraffic.core.Chiusura;
import it.unicam.cs.ids.smarttraffic.core.StatoTratto;

public record DettagliTratto(StatoTratto stato, List<Chiusura> chiusure, List<Avviso> avvisi) {}