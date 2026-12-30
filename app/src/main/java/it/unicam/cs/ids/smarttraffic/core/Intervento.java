package it.unicam.cs.ids.smarttraffic.core;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class Intervento {

    private static final AtomicLong CONTATORE = new AtomicLong();

    private final long id;
    private final Segnalazione segnalazione;
    private final TrattoStradale tratto;
    private final String descrizione;
    private final LocalDateTime dataApertura;
    private final StatoIntervento stato;

    public Intervento(Segnalazione segnalazione, TrattoStradale tratto, String descrizione) {
        this.segnalazione = Objects.requireNonNull(segnalazione, "La segnalazione è obbligatoria");
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione è obbligatoria");
        }
        this.descrizione = descrizione;
        this.id = CONTATORE.incrementAndGet();
        this.dataApertura = LocalDateTime.now();
        this.stato = StatoIntervento.PROGRAMMATO;
    }

    public Segnalazione getSegnalazione() {
        return this.segnalazione;
    }

    public StatoIntervento getStato() {
        return this.stato;
    }
}
