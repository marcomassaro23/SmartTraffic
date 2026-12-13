package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.time.LocalDateTime;

import it.unicam.cs.ids.smarttraffic.core.Notifica;
import it.unicam.cs.ids.smarttraffic.core.OperatoreDellaViabilita;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;

public class GestoreVerifiche {

    private final OperatoreDellaViabilita operatore;
    private final RepositorySegnalazioni repositorySegnalazioni;
    private final ServizioNotifiche servizioNotifiche;
    private final List<Notifica> notificheDaInviare = new ArrayList<>();
    private Segnalazione segnalazioneSelezionata;

    public GestoreVerifiche(OperatoreDellaViabilita operatore,
            RepositorySegnalazioni repositorySegnalazioni, ServizioNotifiche servizioNotifiche) {
        this.operatore = operatore;
        this.repositorySegnalazioni = repositorySegnalazioni;
        this.servizioNotifiche = servizioNotifiche;
    }

    public List<Segnalazione> elencaSegnalazioniInviate() {
        return repositorySegnalazioni.cercaPerStato(StatoSegnalazione.INVIATA);
    }

    public List<Segnalazione> elencaSegnalazioniInVerifica() {
        return repositorySegnalazioni.cercaPerStato(StatoSegnalazione.IN_VERIFICA).stream()
                .filter(segnalazione -> operatore.equals(segnalazione.getOperatore()))
                .toList();
    }

    public void selezionaSegnalazione(Segnalazione segnalazione) {
        segnalazioneSelezionata = segnalazione;
    }

    public boolean prendiInCarico() {
        Objects.requireNonNull(segnalazioneSelezionata, "Nessuna segnalazione selezionata");
        if (!segnalazioneSelezionata.prendiInCarico(operatore)) {
            return false;
        }
        repositorySegnalazioni.salva(segnalazioneSelezionata);
        avvisaCittadino("La tua segnalazione è stata presa in carico");
        return true;
    }

    public void concludiVerifica(StatoSegnalazione esito) {
        Objects.requireNonNull(segnalazioneSelezionata, "Nessuna segnalazione selezionata");
        esito.applicaEsito(segnalazioneSelezionata);
        repositorySegnalazioni.salva(segnalazioneSelezionata);
        avvisaCittadino("La verifica è conclusa: la tua segnalazione è " + esito.name().toLowerCase());
    }

    public void annullaOperazione() { segnalazioneSelezionata = null; }

    public List<Notifica> getNotificheDaInviare() { return List.copyOf(notificheDaInviare); }

    private void avvisaCittadino(String messaggio) {
        Notifica notifica = new Notifica(
            segnalazioneSelezionata.getCittadino(), messaggio, LocalDateTime.now());

        if (!servizioNotifiche.invia(notifica)) {
            notificheDaInviare.add(notifica);
        }
    }
}
