package it.unicam.cs.ids.smarttraffic.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import it.unicam.cs.ids.smarttraffic.core.*;

public class GestoreInterventi {

    private final List<Intervento> interventi = new ArrayList<>();
    private final List<SquadraOperativa> squadre = new ArrayList<>();

    public GestoreInterventi() { }

    public void registraSquadra(SquadraOperativa squadra) {
        squadre.add(Objects.requireNonNull(squadra, "La squadra è obbligatoria"));
    }

    // ---------- UC09 Aprire un intervento ----------
    public Intervento apriIntervento(Segnalazione segnalazione, String descrizione) {
        Objects.requireNonNull(segnalazione, "La segnalazione è obbligatoria");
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

    // ---------- UC14 Assegnare una squadra ----------
    public List<Intervento> elencaInterventiProgrammati() {
        return interventi.stream()
                .filter(i -> i.getStato() == StatoIntervento.PROGRAMMATO)
                .toList();
    }

    public List<SquadraOperativa> elencaSquadreLibere() {
        return squadre.stream().filter(SquadraOperativa::isLibera).toList();
    }

    public void assegnaSquadra(Intervento intervento, SquadraOperativa squadra) {
        Objects.requireNonNull(intervento, "L'intervento è obbligatorio");
        intervento.assegna(squadra);
    }

    // ---------- UC15 Monitorare l'avanzamento ----------
    public List<Intervento> elencaInterventiAttivi() {
        return interventi.stream()
                .filter(i -> i.getStato() != StatoIntervento.COMPLETATO)
                .toList();
    }

    // ---------- UC17 Consultare gli interventi assegnati ----------
    public List<Intervento> elencaInterventiAssegnati(SquadraOperativa squadra) {
        Objects.requireNonNull(squadra, "La squadra è obbligatoria");
        return squadra.getInterventi().stream()
                .filter(i -> i.getStato() != StatoIntervento.COMPLETATO)
                .toList();
    }

    // ---------- UC15 / UC17 dettaglio ----------
    public Intervento cercaIntervento(long id) {
        return interventi.stream()
                .filter(i -> i.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Intervento " + id + " inesistente"));
    }

    // ---------- UC18 Aggiornare lo stato ----------
    public void avanzaStato(Intervento intervento) {
        Objects.requireNonNull(intervento, "L'intervento è obbligatorio");
        switch (intervento.getStato()) {
            case ASSEGNATO -> intervento.avvia();
            case IN_CORSO -> throw new IllegalStateException(
                    "Per completare l'intervento va inserito il rapporto (UC19)");
            default -> throw new IllegalStateException(
                    "Stato non avanzabile: " + intervento.getStato());
        }
    }

    // ---------- UC19 Inserire il rapporto ----------
    public void inserisciRapporto(Intervento intervento, String descrizioneAttivita,
                                  boolean criticita, String descrizioneCriticita) {
        Objects.requireNonNull(intervento, "L'intervento è obbligatorio");
        if (descrizioneAttivita == null || descrizioneAttivita.isBlank()) {
            throw new IllegalArgumentException("La descrizione delle attività è obbligatoria");
        }
        if (criticita && (descrizioneCriticita == null || descrizioneCriticita.isBlank())) {
            throw new IllegalArgumentException("Le criticità indicate vanno descritte");
        }
        Rapporto rapporto = new Rapporto(descrizioneAttivita, criticita, descrizioneCriticita);
        intervento.completa(rapporto);
    }

    // ---------- usata da GestoreChiusure (UC16) ----------
    /** Restituisce l'intervento completato su quel tratto, oppure null se non esiste. */
    public Intervento trovaInterventoCompletato(TrattoStradale tratto) {
        return interventi.stream()
                .filter(i -> i.getTratto() == tratto
                        && i.getStato() == StatoIntervento.COMPLETATO)
                .findFirst()
                .orElse(null);
    }
}