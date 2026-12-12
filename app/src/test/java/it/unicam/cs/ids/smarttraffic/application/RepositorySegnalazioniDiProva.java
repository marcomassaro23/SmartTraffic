package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;

import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;

public class RepositorySegnalazioniDiProva implements RepositorySegnalazioni {

    private final List<Segnalazione> segnalazioniSalvate;

    RepositorySegnalazioniDiProva(List<Segnalazione> segnalazioniSalvate) {
        this.segnalazioniSalvate = segnalazioniSalvate;
    }

    @Override
    public void salva(Segnalazione segnalazione) {
        if (!segnalazioniSalvate.contains(segnalazione)) {
            segnalazioniSalvate.add(segnalazione);
        }
    }

    @Override
    public List<Segnalazione> cercaPerStato(StatoSegnalazione stato) {
        return segnalazioniSalvate.stream()
                .filter(segnalazione -> segnalazione.getStato() == stato)
                .toList();
    }
}
