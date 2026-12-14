package it.unicam.cs.ids.smarttraffic.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import lombok.Getter;

public class SquadraOperativa {

    @Getter
    private final String nome;
    private final List<Intervento> interventi = new ArrayList<>();

    public SquadraOperativa(String nome) {
        this.nome = Objects.requireNonNull(nome, "Il nome della squadra è obbligatorio");
    }

    public List<Intervento> getInterventi() {
        return Collections.unmodifiableList(interventi);
    }

    /** Libera = nessun intervento ASSEGNATO o IN_CORSO (un solo intervento attivo per squadra). */
    public boolean isLibera() {
        return interventi.stream().noneMatch(i ->
                i.getStato() == StatoIntervento.ASSEGNATO
                        || i.getStato() == StatoIntervento.IN_CORSO);
    }

    /** Visibilità di package: solo Intervento.assegna() può aggiungere interventi. */
    void aggiungiIntervento(Intervento intervento) {
        interventi.add(intervento);
    }
}