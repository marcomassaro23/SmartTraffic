package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Intervento;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoIntervento;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GestoreInterventi {

    private final List<Intervento> interventi = new ArrayList<>();

    public GestoreInterventi() {
    }

    // ---------- UC09 Aprire un intervento ----------
    public Intervento apriIntervento(Segnalazione segnalazione, String descrizione) {
        Objects.requireNonNull(segnalazione, "La segnalazione è obbligatoria");

        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione è obbligatoria");
        }

        if (segnalazione.getStato() != StatoSegnalazione.IN_VERIFICA) {
            throw new IllegalStateException("La segnalazione non è stata presa in carico");
        }

        if (esisteInterventoAperto(segnalazione)) {
            throw new IllegalStateException("Esiste già un intervento aperto per questa segnalazione");
        }

        TrattoStradale tratto = segnalazione.getTratto();
        Intervento intervento = new Intervento(segnalazione, tratto, descrizione);
        interventi.add(intervento);
        return intervento;
    }

    private boolean esisteInterventoAperto(Segnalazione segnalazione) {
        return interventi.stream().anyMatch(i ->
                i.getSegnalazione() == segnalazione
                        && i.getStato() != StatoIntervento.COMPLETATO);
    }
}