package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Notifica;
import it.unicam.cs.ids.smarttraffic.core.OperatoreDellaViabilita;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GestoreVerifiche {

    private final OperatoreDellaViabilita operatore;
    private final RepositorySegnalazioni repositorySegnalazioni;
    private final ServizioNotifiche servizioNotifiche;
    private final List<Notifica> notificheDaInviare = new ArrayList<>();
    private Segnalazione segnalazioneSelezionata;

    public GestoreVerifiche(OperatoreDellaViabilita operatore, RepositorySegnalazioni repositorySegnalazioni,
                            ServizioNotifiche servizioNotifiche) {
        this.operatore = Objects.requireNonNull(operatore, "L'operatore della viabilità è obbligatorio");
        this.repositorySegnalazioni = repositorySegnalazioni;
        this.servizioNotifiche = servizioNotifiche;
    }

    public List<Segnalazione> elencaSegnalazioniInviate() {
        return repositorySegnalazioni.cercaPerStato(StatoSegnalazione.INVIATA);
    }

    public void selezionaSegnalazione(Segnalazione segnalazione) {
        this.segnalazioneSelezionata = Objects.requireNonNull(segnalazione, "La segnalazione è obbligatoria");
    }

    public boolean prendiInCarico() {
        if (segnalazioneSelezionata == null) {
            throw new IllegalStateException("Nessuna segnalazione selezionata");
        }
        boolean esito = segnalazioneSelezionata.prendiInCarico(operatore);
        if (esito) {
            repositorySegnalazioni.salva(segnalazioneSelezionata);
            avvisaCittadino("La tua segnalazione è stata presa in carico");
        }
        segnalazioneSelezionata = null;
        return esito;
    }

    private void avvisaCittadino(String messaggio) {
        Notifica notifica = new Notifica(messaggio, LocalDateTime.now(), segnalazioneSelezionata.getCittadino());
        if (!servizioNotifiche.invia(notifica)) {
            aggiungiANotificheDaInviare(notifica);
        }
    }

    private void aggiungiANotificheDaInviare(Notifica notifica) {
        notificheDaInviare.add(notifica);
    }

    public void annullaOperazione() {
        segnalazioneSelezionata = null;
    }

    public List<Notifica> getNotificheDaInviare() {
        return List.copyOf(notificheDaInviare);
    }
}
