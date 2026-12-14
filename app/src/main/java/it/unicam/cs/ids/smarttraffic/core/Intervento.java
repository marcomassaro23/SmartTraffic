package it.unicam.cs.ids.smarttraffic.core;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

import lombok.Getter;

@Getter
public class Intervento {

    private static final AtomicLong CONTATORE = new AtomicLong();

    private final long id;
    private final Segnalazione segnalazione;
    private final TrattoStradale tratto;
    private final String descrizione;
    private final LocalDateTime dataApertura;
    private StatoIntervento stato = StatoIntervento.PROGRAMMATO;
    private SquadraOperativa squadra;
    private Rapporto rapporto;

    public Intervento(Segnalazione segnalazione, TrattoStradale tratto, String descrizione) {
        this.segnalazione = Objects.requireNonNull(segnalazione, "La segnalazione è obbligatoria");
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione è obbligatoria");
        }
        this.descrizione = descrizione;
        this.id = CONTATORE.incrementAndGet();
        this.dataApertura = LocalDateTime.now();
    }

    /** UC14: PROGRAMMATO -> ASSEGNATO */
    public void assegna(SquadraOperativa squadra) {
        Objects.requireNonNull(squadra, "La squadra è obbligatoria");
        if (stato != StatoIntervento.PROGRAMMATO) {
            throw new IllegalStateException("Solo un intervento programmato può essere assegnato");
        }
        if (!squadra.isLibera()) {
            throw new IllegalStateException("La squadra ha già un intervento attivo");
        }
        this.squadra = squadra;
        squadra.aggiungiIntervento(this);
        stato = StatoIntervento.ASSEGNATO;
    }

    /** UC18: ASSEGNATO -> IN_CORSO */
    public void avvia() {
        if (stato != StatoIntervento.ASSEGNATO) {
            throw new IllegalStateException("Solo un intervento assegnato può essere avviato");
        }
        stato = StatoIntervento.IN_CORSO;
    }

    /** UC19: IN_CORSO -> COMPLETATO */
    public void completa(Rapporto rapporto) {
        Objects.requireNonNull(rapporto, "Il rapporto è obbligatorio");
        if (stato != StatoIntervento.IN_CORSO) {
            throw new IllegalStateException("Solo un intervento in corso può essere completato");
        }
        this.rapporto = rapporto;
        stato = StatoIntervento.COMPLETATO;
    }
}